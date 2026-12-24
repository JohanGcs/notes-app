package GUI;

import Kernel.Estudiante;
import Kernel.RegistroEstudiantes;
import Kernel.ServicioNotas;
import Kernel.ValidacionCampoException;
import Kernel.ValidadorApp;
import Persistencia.ArchivoNotasTexto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

// Programa: Interfaz grafica de NotasApp
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class MainWindow extends JFrame {
    private static final String DATA_DIR_NAME = "NotasApp_data";
    private static final String DATA_FILE_NAME = "notasapp.txt";
    private final Path dataDir = Paths.get(System.getProperty("user.home"), DATA_DIR_NAME);
    private final Path dataFile = dataDir.resolve(DATA_FILE_NAME);
    private final RegistroEstudiantes registro = new RegistroEstudiantes();
    private final ValidadorApp validador = new ValidadorApp();
    private final ServicioNotas servicioNotas = new ServicioNotas();
    private final ArchivoNotasTexto archivoNotasTexto = new ArchivoNotasTexto();

    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtApellido = new JTextField(15);
    private final JTextField txtCodigo = new JTextField(10);
    private final JTextField txtParcial1 = new JTextField(5);
    private final JTextField txtParcial2 = new JTextField(5);
    private final JTextField txtFinal = new JTextField(5);

    private final JLabel lblPromedio = new JLabel("Promedio: 0.00", SwingConstants.RIGHT);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Codigo", "Nombre", "Apellido", "Parcial 1", "Parcial 2", "Final", "Definitiva"}, 0) {
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(tableModel);

    public MainWindow() {
        super("NotasApp - Registro de Estudiantes");
        configurarVentana();
        inicializarComponentes();
        setVisible(true);
    }

    private void configurarVentana() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        JPanel panelFormulario = crearPanelFormulario();
        JPanel panelTabla = crearPanelTabla();
        JPanel panelAcciones = crearPanelAcciones();

        add(panelFormulario, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del estudiante"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        agregarCampo(panel, gbc, 0, 0, "Nombre:", txtNombre);
        agregarCampo(panel, gbc, 0, 1, "Apellido:", txtApellido);
        agregarCampo(panel, gbc, 0, 2, "Codigo:", txtCodigo);

        agregarCampo(panel, gbc, 2, 0, "Parcial 1:", txtParcial1);
        agregarCampo(panel, gbc, 2, 1, "Parcial 2:", txtParcial2);
        agregarCampo(panel, gbc, 2, 2, "Final:", txtFinal);

        return panel;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int columna, int fila, String etiqueta, JTextField campo) {
        gbc.gridx = columna;
        gbc.gridy = fila;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = columna + 1;
        panel.add(campo, gbc);
    }

    private JPanel crearPanelTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarSeleccionEnFormulario();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabla);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(lblPromedio, BorderLayout.SOUTH);
        lblPromedio.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        return panel;
    }

    private JPanel crearPanelAcciones() {
        JPanel panel = new JPanel();

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCargar = new JButton("Cargar");
        JButton btnLimpiar = new JButton("Limpiar");

        btnAgregar.addActionListener(e -> agregarEstudiante());
        btnEditar.addActionListener(e -> editarEstudiante());
        btnEliminar.addActionListener(e -> eliminarEstudiante());
        btnGuardar.addActionListener(e -> guardarArchivo());
        btnCargar.addActionListener(e -> cargarArchivo());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        panel.add(btnAgregar);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnGuardar);
        panel.add(btnCargar);
        panel.add(btnLimpiar);

        return panel;
    }

    private void agregarEstudiante() {
        try {
            Estudiante estudiante = leerFormulario();
            if (registro.existeCodigo(estudiante.getCodigo())) {
                throw new ValidacionCampoException("Codigo ya existe. Debe ser unico.");
            }
            actualizarDefinitiva(estudiante);
            registro.agregar(estudiante);
            refrescarTabla();
            limpiarFormulario();
        } catch (ValidacionCampoException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void editarEstudiante() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Debe seleccionar un estudiante para editar.");
            return;
        }

        try {
            Estudiante estudiante = leerFormulario();
            String codigoActual = tableModel.getValueAt(fila, 0).toString();
            if (!codigoActual.equalsIgnoreCase(estudiante.getCodigo()) && registro.existeCodigo(estudiante.getCodigo())) {
                throw new ValidacionCampoException("Codigo ya existe. Debe ser unico.");
            }
            actualizarDefinitiva(estudiante);
            registro.actualizar(fila, estudiante);
            refrescarTabla();
            limpiarFormulario();
        } catch (ValidacionCampoException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminarEstudiante() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Debe seleccionar un estudiante para eliminar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this, "Confirma eliminar el registro?", "Eliminar",
                JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            registro.eliminar(fila);
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void guardarArchivo() {
        try {
            Files.createDirectories(dataDir);
            archivoNotasTexto.guardar(registro.getEstudiantes(), dataFile.toFile());
            JOptionPane.showMessageDialog(this, "Archivo guardado en: " + dataFile);
        } catch (IOException ex) {
            mostrarError("No se pudo guardar el archivo.");
        }
    }

    private void cargarArchivo() {
        if (!Files.exists(dataFile)) {
            mostrarError("No existe archivo guardado en: " + dataFile);
            return;
        }

        try {
            List<Estudiante> estudiantes = archivoNotasTexto.cargar(dataFile.toFile());
            registro.setEstudiantes(estudiantes);
            for (Estudiante estudiante : estudiantes) {
                actualizarDefinitiva(estudiante);
            }
            refrescarTabla();
            limpiarFormulario();
            JOptionPane.showMessageDialog(this, "Archivo cargado desde: " + dataFile);
        } catch (IOException ex) {
            mostrarError("No se pudo cargar el archivo.");
        }
    }

    private Estudiante leerFormulario() {
        Estudiante estudiante = new Estudiante();

        String nombre = txtNombre.getText();
        String apellido = txtApellido.getText();
        String codigo = txtCodigo.getText();
        double parcial1 = validador.convertirDouble(txtParcial1.getText(), "parcial 1");
        double parcial2 = validador.convertirDouble(txtParcial2.getText(), "parcial 2");
        double examenFinal = validador.convertirDouble(txtFinal.getText(), "examen final");

        validador.validarNombreApellido(nombre, "nombre");
        validador.validarNombreApellido(apellido, "apellido");
        validador.validarCodigo(codigo);
        validador.validarNota(parcial1, "parcial 1");
        validador.validarNota(parcial2, "parcial 2");
        validador.validarNota(examenFinal, "examen final");

        estudiante.setNombre(nombre.trim());
        estudiante.setApellido(apellido.trim());
        estudiante.setCodigo(codigo.trim());
        estudiante.setParcial1(parcial1);
        estudiante.setParcial2(parcial2);
        estudiante.setExamenFinal(examenFinal);

        return estudiante;
    }

    private void actualizarDefinitiva(Estudiante estudiante) {
        estudiante.setDefinitiva(servicioNotas.calcularDefinitiva(estudiante));
    }

    private void refrescarTabla() {
        tableModel.setRowCount(0);
        for (Estudiante estudiante : registro.getEstudiantes()) {
            tableModel.addRow(new Object[]{
                    estudiante.getCodigo(),
                    estudiante.getNombre(),
                    estudiante.getApellido(),
                    formatearNumero(estudiante.getParcial1()),
                    formatearNumero(estudiante.getParcial2()),
                    formatearNumero(estudiante.getExamenFinal()),
                    formatearNumero(estudiante.getDefinitiva())
            });
        }
        actualizarPromedio();
    }

    private void actualizarPromedio() {
        double promedio = servicioNotas.calcularPromedio(registro.getEstudiantes());
        lblPromedio.setText("Promedio: " + formatearNumero(promedio));
    }

    private String formatearNumero(double numero) {
        return String.format(Locale.US, "%.2f", numero);
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }

        txtCodigo.setText(tableModel.getValueAt(fila, 0).toString());
        txtNombre.setText(tableModel.getValueAt(fila, 1).toString());
        txtApellido.setText(tableModel.getValueAt(fila, 2).toString());
        txtParcial1.setText(tableModel.getValueAt(fila, 3).toString());
        txtParcial2.setText(tableModel.getValueAt(fila, 4).toString());
        txtFinal.setText(tableModel.getValueAt(fila, 5).toString());
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtParcial1.setText("");
        txtParcial2.setText("");
        txtFinal.setText("");
        tabla.clearSelection();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validacion", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::new);
    }
}
