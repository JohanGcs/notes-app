package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import controlador.ControladorNotas;
import modelo.Estudiante;
import modelo.ResumenCurso;
import modelo.ValidacionException;
import persistencia.ResultadoCarga;
import servicio.CalculadoraNotas;
import util.Formato;
import vista.componentes.BarraDesplazamientoUI;
import vista.componentes.BarraEstado;
import vista.componentes.BotonModerno;
import vista.componentes.CampoTexto;
import vista.componentes.Dialogos;
import vista.componentes.Encabezado;
import vista.componentes.Icono;
import vista.componentes.PanelTarjeta;
import vista.componentes.TarjetaIndicador;
import vista.componentes.Tema;
import vista.tabla.TablaEstudiantes;

/**
 * Ventana principal de NotasApp (la "V" de MVC).
 *
 * <p>Distribución:</p>
 * <pre>
 * ┌──────────────────────── Encabezado + acciones ────────────────────────┐
 * │ [Estudiantes] [Promedio] [Aprobados] [Reprobados]   ← indicadores     │
 * │ ┌ Formulario ┐ ┌──────────── Tabla con búsqueda ──────────────────┐   │
 * │ │            │ │                                                   │   │
 * │ └────────────┘ └───────────────────────────────────────────────────┘   │
 * └──────────────────────── Barra de estado ──────────────────────────────┘
 * </pre>
 *
 * <p>La ventana no contiene reglas de negocio: traduce las acciones del
 * usuario en llamadas a {@link ControladorNotas} y muestra los resultados.
 * Se refresca automáticamente cada vez que el controlador notifica un cambio.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ControladorNotas controlador;

    private final Encabezado encabezado =
            new Encabezado("NotasApp", "Gestión de calificaciones del curso");
    private final TarjetaIndicador indicadorTotal = new TarjetaIndicador(
            "Estudiantes", Icono.Tipo.ESTUDIANTES, Tema.PRIMARIO_SUAVE, Tema.PRIMARIO);
    private final TarjetaIndicador indicadorPromedio = new TarjetaIndicador(
            "Promedio del curso", Icono.Tipo.PROMEDIO, new java.awt.Color(0xF4EBFF), Tema.ACENTO);
    private final TarjetaIndicador indicadorAprobados = new TarjetaIndicador(
            "Aprobados", Icono.Tipo.APROBADO, Tema.EXITO_SUAVE, Tema.EXITO_OSCURO);
    private final TarjetaIndicador indicadorReprobados = new TarjetaIndicador(
            "Reprobados", Icono.Tipo.REPROBADO, Tema.PELIGRO_SUAVE, Tema.PELIGRO_OSCURO);

    private final PanelFormulario formulario;
    private final TablaEstudiantes tabla = new TablaEstudiantes(new CalculadoraNotas());
    private final CampoTexto campoBusqueda = new CampoTexto("Buscar por código o nombre…", Icono.Tipo.BUSCAR);
    private final JLabel conteoTabla = Tema.subtitulo(" ");
    private final BotonModerno botonEliminar =
            new BotonModerno("Eliminar", BotonModerno.Variante.PELIGRO, Icono.Tipo.ELIMINAR);
    private final BarraEstado barraEstado = new BarraEstado();

    /**
     * Construye la ventana. No la muestra ni carga datos: para eso está
     * {@link #iniciar()}.
     *
     * @param controlador controlador de la aplicación
     */
    public VentanaPrincipal(ControladorNotas controlador) {
        super("NotasApp · Gestión de calificaciones");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.formulario = new PanelFormulario(controlador);

        configurarVentana();
        construir();
        configurarEventos();
        configurarAtajos();
        controlador.agregarOyente(this::refrescar);
        refrescar();
    }

    /** Muestra la ventana y carga los datos guardados. */
    public void iniciar() {
        setVisible(true);
        SwingUtilities.invokeLater(() -> {
            cargarDatos(true);
            formulario.enfocar();
        });
    }

    // ------------------------------------------------------------------
    // Construcción
    // ------------------------------------------------------------------

    private void configurarVentana() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1320, pantalla.width - 80), Math.min(900, pantalla.height - 100));
        setLocationRelativeTo(null);
        setIconImage(IconoAplicacion.crear(64));
        getContentPane().setBackground(Tema.FONDO);
        getContentPane().setLayout(new BorderLayout());
    }

    private void construir() {
        BotonModerno botonRecargar = new BotonModerno("Recargar", BotonModerno.Variante.TRANSLUCIDO, Icono.Tipo.RECARGAR);
        BotonModerno botonExportar = new BotonModerno("Exportar CSV", BotonModerno.Variante.TRANSLUCIDO, Icono.Tipo.EXPORTAR);
        BotonModerno botonGuardar = new BotonModerno("Guardar", BotonModerno.Variante.CLARO, Icono.Tipo.GUARDAR);
        botonRecargar.setToolTipText("Vuelve a leer el archivo de datos");
        botonExportar.setToolTipText("Exporta el listado con definitivas a Excel / CSV");
        botonGuardar.setToolTipText("Guarda los cambios (Ctrl+S)");
        botonRecargar.addActionListener(e -> recargar());
        botonExportar.addActionListener(e -> exportarCsv());
        botonGuardar.addActionListener(e -> guardar());
        encabezado.agregarAccion(botonRecargar);
        encabezado.agregarAccion(botonExportar);
        encabezado.agregarAccion(botonGuardar);
        encabezado.setSubtitulo("Gestión de calificaciones  ·  " + controlador.getUbicacionDatos());

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 16, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicadorTotal);
        indicadores.add(indicadorPromedio);
        indicadores.add(indicadorAprobados);
        indicadores.add(indicadorReprobados);

        // El formulario va dentro de un desplazable transparente: en pantallas
        // bajas aparece una barra en lugar de aplastar los campos.
        JScrollPane desplazableFormulario = new JScrollPane(formulario,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazableFormulario.setBorder(BorderFactory.createEmptyBorder());
        desplazableFormulario.setOpaque(false);
        desplazableFormulario.getViewport().setOpaque(false);
        desplazableFormulario.getVerticalScrollBar().setUI(new BarraDesplazamientoUI());
        desplazableFormulario.getVerticalScrollBar().setOpaque(false);
        desplazableFormulario.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        desplazableFormulario.getVerticalScrollBar().setUnitIncrement(16);
        desplazableFormulario.setPreferredSize(new Dimension(380, 0));

        JPanel zonaTrabajo = new JPanel(new BorderLayout(16, 0));
        zonaTrabajo.setOpaque(false);
        zonaTrabajo.add(desplazableFormulario, BorderLayout.WEST);
        zonaTrabajo.add(crearTarjetaTabla(), BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        cuerpo.add(indicadores, BorderLayout.NORTH);
        cuerpo.add(zonaTrabajo, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
        add(barraEstado, BorderLayout.SOUTH);
    }

    private JPanel crearTarjetaTabla() {
        PanelTarjeta tarjeta = new PanelTarjeta(new BorderLayout(0, 14), 0);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(20, 0, 6, 0));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(Tema.titulo("Estudiantes registrados", 17));
        textos.add(conteoTabla);

        campoBusqueda.setPreferredSize(new Dimension(270, Tema.ALTO_CONTROL));
        botonEliminar.setEnabled(false);
        botonEliminar.setToolTipText("Elimina el estudiante seleccionado (Supr)");

        JPanel herramientas = new JPanel(new BorderLayout(10, 0));
        herramientas.setOpaque(false);
        herramientas.add(campoBusqueda, BorderLayout.CENTER);
        herramientas.add(botonEliminar, BorderLayout.EAST);

        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 22));
        barra.add(textos, BorderLayout.CENTER);
        barra.add(herramientas, BorderLayout.EAST);

        JScrollPane desplazable = new JScrollPane(tabla);
        desplazable.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE));
        desplazable.getViewport().setBackground(Tema.SUPERFICIE);
        desplazable.setOpaque(false);
        desplazable.getVerticalScrollBar().setUI(new BarraDesplazamientoUI());
        desplazable.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        desplazable.getVerticalScrollBar().setUnitIncrement(16);
        desplazable.getHorizontalScrollBar().setUI(new BarraDesplazamientoUI());
        JLabel esquina = new JLabel();
        esquina.setOpaque(true);
        esquina.setBackground(Tema.FILA_ALTERNA);
        desplazable.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);

        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(desplazable, BorderLayout.CENTER);
        return tarjeta;
    }

    private void configurarEventos() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        formulario.alEnviar(this::enviarFormulario);
        formulario.alCancelar(this::cancelarEdicion);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Optional<Estudiante> seleccionado = tabla.getSeleccionado();
            botonEliminar.setEnabled(seleccionado.isPresent());
            seleccionado.ifPresent(formulario::editar);
        });

        botonEliminar.addActionListener(e -> eliminarSeleccionado());

        campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltro();
            }
        });
    }

    private void configurarAtajos() {
        int ctrl = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        registrarAtajo(KeyStroke.getKeyStroke(KeyEvent.VK_S, ctrl), "guardar", this::guardar);
        registrarAtajo(KeyStroke.getKeyStroke(KeyEvent.VK_N, ctrl), "nuevo", () -> {
            cancelarEdicion();
            formulario.enfocar();
        });
        registrarAtajo(KeyStroke.getKeyStroke(KeyEvent.VK_F, ctrl), "buscar", () -> {
            campoBusqueda.requestFocusInWindow();
            campoBusqueda.selectAll();
        });
        registrarAtajo(KeyStroke.getKeyStroke(KeyEvent.VK_E, ctrl | InputEvent.SHIFT_DOWN_MASK),
                "exportar", this::exportarCsv);

        tabla.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "eliminar");
        tabla.getActionMap().put("eliminar", accion(this::eliminarSeleccionado));
    }

    private void registrarAtajo(KeyStroke tecla, String nombre, Runnable accion) {
        JComponent raiz = getRootPane();
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nombre);
        raiz.getActionMap().put(nombre, accion(accion));
    }

    private static AbstractAction accion(Runnable accion) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        };
    }

    // ------------------------------------------------------------------
    // Acciones del usuario
    // ------------------------------------------------------------------

    private void enviarFormulario() {
        try {
            Optional<String> enEdicion = formulario.getCodigoEnEdicion();
            Estudiante estudiante;
            if (enEdicion.isPresent()) {
                estudiante = controlador.actualizar(enEdicion.get(), formulario.getDatos());
                barraEstado.mostrar("Se actualizó a " + estudiante.getNombreCompleto() + ".", BarraEstado.Tipo.EXITO);
            } else {
                estudiante = controlador.registrar(formulario.getDatos());
                barraEstado.mostrar("Se registró a " + estudiante.getNombreCompleto()
                        + " con definitiva " + Formato.nota(controlador.definitiva(estudiante)) + ".",
                        BarraEstado.Tipo.EXITO);
            }
            formulario.limpiar();
            formulario.enfocar();
        } catch (ValidacionException e) {
            formulario.mostrarError(e);
            barraEstado.mostrar(e.getMessage(), BarraEstado.Tipo.ERROR);
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void cancelarEdicion() {
        tabla.clearSelection();
        formulario.limpiar();
    }

    private void eliminarSeleccionado() {
        Optional<Estudiante> seleccionado = tabla.getSeleccionado();
        if (seleccionado.isEmpty()) {
            barraEstado.mostrar("Selecciona un estudiante en la tabla para eliminarlo.", BarraEstado.Tipo.ADVERTENCIA);
            return;
        }
        Estudiante estudiante = seleccionado.get();
        boolean confirmado = Dialogos.confirmar(this, "Eliminar estudiante",
                "¿Eliminar a " + estudiante.getNombreCompleto() + " (" + estudiante.getCodigo() + ")?\n"
                        + "Podrás recuperarlo con «Recargar» mientras no guardes.",
                "Eliminar");
        if (confirmado && controlador.eliminar(estudiante.getCodigo())) {
            formulario.limpiar();
            barraEstado.mostrar("Se eliminó a " + estudiante.getNombreCompleto() + ".", BarraEstado.Tipo.INFO);
        }
    }

    /**
     * Guarda en disco.
     *
     * @return {@code true} si se guardó correctamente
     */
    private boolean guardar() {
        try {
            controlador.guardar();
            barraEstado.mostrar("Datos guardados en " + controlador.getUbicacionDatos() + ".", BarraEstado.Tipo.EXITO);
            return true;
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo guardar",
                    "No fue posible escribir el archivo:\n" + controlador.getUbicacionDatos()
                            + "\n\nDetalle: " + descripcion(e));
            barraEstado.mostrar("Error al guardar.", BarraEstado.Tipo.ERROR);
            return false;
        }
    }

    private void recargar() {
        if (controlador.hayCambiosSinGuardar()) {
            Dialogos.Respuesta respuesta = Dialogos.preguntarCambios(this,
                    "Al recargar se perderán los cambios que no has guardado.\n¿Deseas guardarlos primero?");
            if (respuesta == Dialogos.Respuesta.CANCELAR
                    || (respuesta == Dialogos.Respuesta.GUARDAR && !guardar())) {
                return;
            }
        }
        cargarDatos(false);
    }

    /**
     * Carga los datos del archivo y reporta advertencias o errores.
     *
     * @param inicial {@code true} en el arranque, donde un archivo inexistente es normal
     */
    private void cargarDatos(boolean inicial) {
        try {
            ResultadoCarga resultado = controlador.cargar();
            formulario.limpiar();
            int cantidad = resultado.estudiantes().size();
            if (resultado.tieneAdvertencias()) {
                mostrarAdvertenciasCarga(resultado.advertencias());
                barraEstado.mostrar("Se cargaron " + cantidad + " estudiantes; "
                        + resultado.advertencias().size() + " líneas se omitieron.", BarraEstado.Tipo.ADVERTENCIA);
            } else if (inicial && cantidad == 0) {
                barraEstado.mostrar("Bienvenido. Registra tu primer estudiante.", BarraEstado.Tipo.INFO);
            } else {
                barraEstado.mostrar("Se cargaron " + cantidad + " estudiantes.", BarraEstado.Tipo.EXITO);
            }
        } catch (IOException e) {
            Dialogos.error(this, "No se pudieron cargar los datos",
                    "No fue posible leer el archivo:\n" + controlador.getUbicacionDatos()
                            + "\n\nDetalle: " + descripcion(e));
            barraEstado.mostrar("Error al cargar los datos.", BarraEstado.Tipo.ERROR);
        }
    }

    private void mostrarAdvertenciasCarga(List<String> advertencias) {
        JTextArea detalle = new JTextArea(String.join("\n", advertencias));
        detalle.setEditable(false);
        detalle.setFont(Tema.fuente(java.awt.Font.PLAIN, 12));
        detalle.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane desplazable = new JScrollPane(detalle);
        desplazable.setPreferredSize(new Dimension(520, Math.min(220, 40 + advertencias.size() * 18)));
        desplazable.setBorder(BorderFactory.createLineBorder(Tema.BORDE));

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.add(new JLabel("Algunas líneas del archivo tenían datos inválidos y se omitieron:"),
                BorderLayout.NORTH);
        contenido.add(desplazable, BorderLayout.CENTER);
        contenido.add(new JLabel("Si guardas ahora, esas líneas se eliminarán del archivo."), BorderLayout.SOUTH);
        Dialogos.advertencia(this, "Datos omitidos", contenido);
    }

    private void exportarCsv() {
        if (controlador.listar().isEmpty()) {
            barraEstado.mostrar("No hay estudiantes para exportar.", BarraEstado.Tipo.ADVERTENCIA);
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("notas_" + LocalDate.now() + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destino = selector.getSelectedFile().toPath();
        if (!destino.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) {
            destino = destino.resolveSibling(destino.getFileName() + ".csv");
        }
        if (Files.exists(destino) && !Dialogos.confirmar(this, "Reemplazar archivo",
                "El archivo " + destino.getFileName() + " ya existe. ¿Deseas reemplazarlo?", "Reemplazar")) {
            return;
        }

        try {
            controlador.exportarCsv(destino);
            barraEstado.mostrar("Listado exportado a " + destino + ".", BarraEstado.Tipo.EXITO);
        } catch (IOException e) {
            Dialogos.error(this, "No se pudo exportar",
                    "No fue posible escribir el archivo:\n" + destino + "\n\nDetalle: " + descripcion(e));
        }
    }

    private void salir() {
        if (controlador.hayCambiosSinGuardar()) {
            Dialogos.Respuesta respuesta = Dialogos.preguntarCambios(this,
                    "Hay cambios sin guardar. ¿Deseas guardarlos antes de salir?");
            if (respuesta == Dialogos.Respuesta.CANCELAR
                    || (respuesta == Dialogos.Respuesta.GUARDAR && !guardar())) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    // ------------------------------------------------------------------
    // Actualización de la vista
    // ------------------------------------------------------------------

    /** Vuelve a pintar tabla, indicadores y estado de guardado desde el controlador. */
    private void refrescar() {
        List<Estudiante> estudiantes = controlador.listar();
        tabla.setEstudiantes(estudiantes);
        botonEliminar.setEnabled(tabla.getSeleccionado().isPresent());
        actualizarConteo();

        ResumenCurso resumen = controlador.resumen();
        if (resumen.estaVacio()) {
            indicadorTotal.actualizar("0", "Sin registros");
            indicadorPromedio.actualizar("—", "Escala de 0.0 a 5.0");
            indicadorAprobados.actualizar("0", "Nota mínima " + Formato.nota(CalculadoraNotas.NOTA_APROBATORIA));
            indicadorReprobados.actualizar("0", " ");
        } else {
            indicadorTotal.actualizar(String.valueOf(resumen.total()),
                    "Mejor definitiva: " + Formato.nota(resumen.notaMaxima()));
            indicadorPromedio.actualizar(Formato.nota(resumen.promedio()),
                    "Rango " + Formato.nota(resumen.notaMinima()) + " – " + Formato.nota(resumen.notaMaxima()));
            indicadorAprobados.actualizar(String.valueOf(resumen.aprobados()),
                    Formato.porcentaje(resumen.porcentajeAprobacion()) + " del curso");
            indicadorReprobados.actualizar(String.valueOf(resumen.reprobados()),
                    Formato.porcentaje(100 - resumen.porcentajeAprobacion()) + " del curso");
        }

        boolean pendientes = controlador.hayCambiosSinGuardar();
        barraEstado.setCambiosSinGuardar(pendientes);
        getRootPane().putClientProperty("Window.documentModified", pendientes);
        setTitle((pendientes ? "• " : "") + "NotasApp · Gestión de calificaciones");
    }

    private void aplicarFiltro() {
        tabla.filtrar(campoBusqueda.getText());
        actualizarConteo();
    }

    private void actualizarConteo() {
        int total = tabla.getTotal();
        int visibles = tabla.getVisibles();
        String texto = total == 0 ? "Sin estudiantes"
                : visibles == total ? total + (total == 1 ? " estudiante" : " estudiantes")
                : "Mostrando " + visibles + " de " + total;
        conteoTabla.setText(texto + "  ·  clic en una fila para editarla");
    }

    private static String descripcion(IOException e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
