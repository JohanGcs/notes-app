package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import controlador.ControladorNotas;
import controlador.DatosFormulario;
import modelo.Campo;
import modelo.EstadoAcademico;
import modelo.Estudiante;
import modelo.ValidacionException;
import servicio.CalculadoraNotas;
import servicio.ValidadorEstudiante;
import util.Formato;
import vista.componentes.BotonModerno;
import vista.componentes.Chip;
import vista.componentes.CampoTexto;
import vista.componentes.Icono;
import vista.componentes.PanelTarjeta;
import vista.componentes.Tema;

/**
 * Formulario para registrar o editar un estudiante.
 *
 * <p>Funciona en dos modos: <b>nuevo</b> (agrega un estudiante) y
 * <b>edición</b> (modifica el seleccionado en la tabla). Mientras el usuario
 * escribe las notas muestra una vista previa de la definitiva y del estado.
 * Los errores de validación se señalan en el propio campo, con un mensaje bajo
 * el formulario, y desaparecen en cuanto el usuario corrige el dato.</p>
 *
 * <p>Atajos: <kbd>Enter</kbd> envía el formulario y <kbd>Esc</kbd> lo limpia.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class PanelFormulario extends PanelTarjeta implements Scrollable {

    private static final long serialVersionUID = 1L;

    private final transient ControladorNotas controlador;

    private final CampoTexto campoCodigo = new CampoTexto("Ej. 2025102001");
    private final CampoTexto campoNombre = new CampoTexto("Ej. María José");
    private final CampoTexto campoApellido = new CampoTexto("Ej. Gómez Muñoz");
    private final CampoTexto campoParcial1 = new CampoTexto("0.0 – 5.0");
    private final CampoTexto campoParcial2 = new CampoTexto("0.0 – 5.0");
    private final CampoTexto campoFinal = new CampoTexto("0.0 – 5.0");

    /** Relación entre cada campo lógico y su componente visual. */
    private final transient Map<Campo, CampoTexto> campos = new EnumMap<>(Campo.class);

    private final JLabel titulo = Tema.titulo("Nuevo estudiante", 17);
    private final JLabel subtitulo = Tema.subtitulo("Completa los datos y las tres calificaciones.");
    private final JLabel mensajeError = new JLabel();
    private final JLabel valorPrevio = new JLabel("—");
    private final Chip chipPrevio = new Chip();

    private final BotonModerno botonEnviar =
            new BotonModerno("Agregar estudiante", BotonModerno.Variante.PRIMARIO, Icono.Tipo.AGREGAR);
    private final BotonModerno botonCancelar =
            new BotonModerno("Limpiar", BotonModerno.Variante.SECUNDARIO, Icono.Tipo.CERRAR);

    /** Código del estudiante en edición; {@code null} en modo nuevo. */
    private String codigoEnEdicion;

    private transient Runnable accionEnviar = () -> { };
    private transient Runnable accionCancelar = () -> { };

    /**
     * Crea el formulario.
     *
     * @param controlador controlador usado para la vista previa de la definitiva
     */
    public PanelFormulario(ControladorNotas controlador) {
        super(new GridBagLayout(), 22);
        this.controlador = Objects.requireNonNull(controlador, "controlador");

        campos.put(Campo.CODIGO, campoCodigo);
        campos.put(Campo.NOMBRE, campoNombre);
        campos.put(Campo.APELLIDO, campoApellido);
        campos.put(Campo.PARCIAL_1, campoParcial1);
        campos.put(Campo.PARCIAL_2, campoParcial2);
        campos.put(Campo.EXAMEN_FINAL, campoFinal);

        construir();
        configurarEventos();
        actualizarVistaPrevia();
    }

    // ------------------------------------------------------------------
    // API pública
    // ------------------------------------------------------------------

    /**
     * Define la acción que se ejecuta al pulsar el botón principal o Enter.
     *
     * @param accion acción a ejecutar
     */
    public void alEnviar(Runnable accion) {
        this.accionEnviar = Objects.requireNonNull(accion, "accion");
    }

    /**
     * Define la acción que se ejecuta al pulsar Limpiar/Cancelar o Esc.
     *
     * @param accion acción a ejecutar
     */
    public void alCancelar(Runnable accion) {
        this.accionCancelar = Objects.requireNonNull(accion, "accion");
    }

    /** @return los textos escritos en el formulario, sin validar */
    public DatosFormulario getDatos() {
        return new DatosFormulario(campoCodigo.getText(), campoNombre.getText(), campoApellido.getText(),
                campoParcial1.getText(), campoParcial2.getText(), campoFinal.getText());
    }

    /** @return el código del estudiante en edición, o vacío en modo nuevo */
    public Optional<String> getCodigoEnEdicion() {
        return Optional.ofNullable(codigoEnEdicion);
    }

    /**
     * Carga un estudiante y pasa a modo edición.
     *
     * @param estudiante estudiante a editar
     */
    public void editar(Estudiante estudiante) {
        limpiarErrores();
        codigoEnEdicion = estudiante.getCodigo();
        campoCodigo.setText(estudiante.getCodigo());
        campoNombre.setText(estudiante.getNombre());
        campoApellido.setText(estudiante.getApellido());
        campoParcial1.setText(Double.toString(estudiante.getParcial1()));
        campoParcial2.setText(Double.toString(estudiante.getParcial2()));
        campoFinal.setText(Double.toString(estudiante.getExamenFinal()));

        titulo.setText("Editar estudiante");
        subtitulo.setText("Modifica los datos de " + estudiante.getNombreCompleto() + ".");
        botonEnviar.setText("Guardar cambios");
        botonEnviar.setIcon(new Icono(Icono.Tipo.GUARDAR, 16, null));
        botonCancelar.setText("Cancelar");
    }

    /** Vacía el formulario y vuelve a modo nuevo. */
    public void limpiar() {
        codigoEnEdicion = null;
        for (CampoTexto campo : campos.values()) {
            campo.setText("");
        }
        limpiarErrores();
        titulo.setText("Nuevo estudiante");
        subtitulo.setText("Completa los datos y las tres calificaciones.");
        botonEnviar.setText("Agregar estudiante");
        botonEnviar.setIcon(new Icono(Icono.Tipo.AGREGAR, 16, null));
        botonCancelar.setText("Limpiar");
    }

    /**
     * Señala un error de validación en su campo y le devuelve el foco.
     *
     * @param error error a mostrar
     */
    public void mostrarError(ValidacionException error) {
        limpiarErrores();
        CampoTexto campo = campos.get(error.getCampo());
        if (campo != null) {
            campo.setError(true);
            campo.requestFocusInWindow();
            campo.selectAll();
        }
        mensajeError.setText("<html>" + Tema.html(error.getMessage()) + "</html>");
        mensajeError.setVisible(true);
        revalidate();
    }

    /** Pone el foco en el primer campo. */
    public void enfocar() {
        campoCodigo.requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // Scrollable: el formulario ocupa todo el alto disponible y solo muestra
    // barra de desplazamiento en pantallas pequeñas.
    // ------------------------------------------------------------------

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height - 32;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }

    // ------------------------------------------------------------------
    // Construcción
    // ------------------------------------------------------------------

    private void construir() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        add(titulo, posicion(c, 0));
        add(subtitulo, posicion(c, 4));

        add(seccion("DATOS PERSONALES"), posicion(c, 16));
        agregarCampo(c, "Código", campoCodigo, 10);

        JPanel nombres = new JPanel(new GridLayout(2, 2, 10, 6));
        nombres.setOpaque(false);
        nombres.add(Tema.etiqueta("Nombre"));
        nombres.add(Tema.etiqueta("Apellido"));
        nombres.add(campoNombre);
        nombres.add(campoApellido);
        add(nombres, posicion(c, 10));

        add(seccion("CALIFICACIONES"), posicion(c, 18));
        JPanel notas = new JPanel(new GridLayout(2, 3, 10, 6));
        notas.setOpaque(false);
        notas.add(Tema.etiqueta("Parcial 1 · " + peso(CalculadoraNotas.PESO_PARCIAL_1)));
        notas.add(Tema.etiqueta("Parcial 2 · " + peso(CalculadoraNotas.PESO_PARCIAL_2)));
        notas.add(Tema.etiqueta("Final · " + peso(CalculadoraNotas.PESO_EXAMEN_FINAL)));
        notas.add(campoParcial1);
        notas.add(campoParcial2);
        notas.add(campoFinal);
        add(notas, posicion(c, 10));

        add(crearVistaPrevia(), posicion(c, 14));

        mensajeError.setFont(Tema.fuente(Font.PLAIN, 12));
        mensajeError.setForeground(Tema.PELIGRO_OSCURO);
        mensajeError.setIcon(new Icono(Icono.Tipo.ALERTA, 16, Tema.PELIGRO));
        mensajeError.setIconTextGap(8);
        mensajeError.setVisible(false);
        add(mensajeError, posicion(c, 12));

        JPanel botones = new JPanel(new BorderLayout(10, 0));
        botones.setOpaque(false);
        botones.add(botonEnviar, BorderLayout.CENTER);
        botones.add(botonCancelar, BorderLayout.EAST);
        add(botones, posicion(c, 14));

        JLabel atajos = Tema.subtitulo("Enter para guardar  ·  Esc para limpiar");
        atajos.setForeground(Tema.TEXTO_TENUE);
        atajos.setFont(Tema.fuente(Font.PLAIN, 11));
        add(atajos, posicion(c, 8));

        // Relleno que empuja el contenido hacia arriba.
        c.weighty = 1;
        add(Box.createGlue(), posicion(c, 0));

        for (CampoTexto campo : campos.values()) {
            campo.setColumns(1); // El ancho lo decide la distribución, no el número de columnas.
        }
        campoCodigo.setToolTipText("Hasta " + ValidadorEstudiante.LONGITUD_MAXIMA_CODIGO
                + " caracteres: letras, números y guiones.");
    }

    private JPanel crearVistaPrevia() {
        JPanel caja = new JPanel(new BorderLayout(12, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suavizar(g.create());
                g2.setColor(Tema.PRIMARIO_SUAVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Tema.RADIO_CONTROL, Tema.RADIO_CONTROL);
                g2.dispose();
            }
        };
        caja.setOpaque(false);
        caja.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 0));
        textos.setOpaque(false);
        JLabel etiqueta = new JLabel("Definitiva estimada");
        etiqueta.setFont(Tema.fuente(Font.BOLD, 11));
        etiqueta.setForeground(Tema.PRIMARIO_OSCURO);
        valorPrevio.setFont(Tema.fuente(Font.BOLD, 20));
        valorPrevio.setForeground(Tema.PRIMARIO_OSCURO);
        textos.add(etiqueta);
        textos.add(valorPrevio);

        JPanel contenedorChip = new JPanel(new GridBagLayout());
        contenedorChip.setOpaque(false);
        contenedorChip.add(chipPrevio);

        caja.add(textos, BorderLayout.CENTER);
        caja.add(contenedorChip, BorderLayout.EAST);
        return caja;
    }

    /** Agrega una etiqueta y, debajo, su campo. */
    private void agregarCampo(GridBagConstraints c, String etiqueta, CampoTexto campo, int separacion) {
        add(Tema.etiqueta(etiqueta), posicion(c, separacion));
        add(campo, posicion(c, 6));
    }

    private static GridBagConstraints posicion(GridBagConstraints c, int margenSuperior) {
        GridBagConstraints copia = (GridBagConstraints) c.clone();
        copia.insets = new Insets(margenSuperior, 0, 0, 0);
        c.gridy++;
        return copia;
    }

    private static JLabel seccion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.BOLD, 11));
        etiqueta.setForeground(Tema.PRIMARIO);
        etiqueta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));
        return etiqueta;
    }

    private static String peso(double peso) {
        return Math.round(peso * 100) + "%";
    }

    // ------------------------------------------------------------------
    // Eventos
    // ------------------------------------------------------------------

    private void configurarEventos() {
        botonEnviar.addActionListener(e -> accionEnviar.run());
        botonCancelar.addActionListener(e -> accionCancelar.run());

        for (Map.Entry<Campo, CampoTexto> entrada : campos.entrySet()) {
            CampoTexto campo = entrada.getValue();
            campo.addActionListener(e -> accionEnviar.run()); // Enter
            campo.getDocument().addDocumentListener(new CambioTexto(campo));
        }

        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        getActionMap().put("cancelar", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                accionCancelar.run();
            }
        });
    }

    private void limpiarErrores() {
        for (CampoTexto campo : campos.values()) {
            campo.setError(false);
        }
        mensajeError.setVisible(false);
    }

    private void actualizarVistaPrevia() {
        OptionalDouble definitiva = controlador.previsualizarDefinitiva(getDatos());
        if (definitiva.isPresent()) {
            double valor = definitiva.getAsDouble();
            EstadoAcademico estado = controlador.estado(valor);
            valorPrevio.setText(Formato.nota(valor));
            chipPrevio.configurar(estado.getEtiqueta(), Tema.fondoEstado(estado), Tema.textoEstado(estado));
        } else {
            valorPrevio.setText("—");
            chipPrevio.configurar("Pendiente", Color.WHITE, Tema.TEXTO_TENUE);
        }
    }

    /** Al editar un campo: retira su marca de error y recalcula la vista previa. */
    private final class CambioTexto implements DocumentListener {
        private final CampoTexto campo;

        CambioTexto(CampoTexto campo) {
            this.campo = campo;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            alCambiar();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            alCambiar();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            alCambiar();
        }

        private void alCambiar() {
            if (campo.isError()) {
                campo.setError(false);
                mensajeError.setVisible(false);
            }
            actualizarVistaPrevia();
        }
    }
}
