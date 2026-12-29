package principal;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import controlador.ControladorNotas;
import persistencia.ExportadorCsv;
import persistencia.RepositorioArchivoTexto;
import persistencia.RepositorioEstudiantes;
import servicio.CalculadoraNotas;
import servicio.RegistroEstudiantes;
import servicio.ValidadorEstudiante;
import vista.VentanaPrincipal;
import vista.componentes.Tema;

/**
 * Punto de entrada de NotasApp.
 *
 * <p>Actúa como "raíz de composición": crea todas las dependencias, las conecta
 * y abre la ventana en el hilo de eventos de Swing. Ninguna otra clase crea sus
 * propias dependencias, lo que facilita probarlas por separado.</p>
 *
 * <p>Por defecto los datos se guardan en {@code ~/NotasApp_data/notasapp.txt}
 * (la misma ubicación de la versión anterior). Se puede usar otro archivo con la
 * propiedad del sistema {@code notasapp.datos}:</p>
 *
 * <pre>java -Dnotasapp.datos=C:\ruta\curso.txt -jar NotasApp.jar</pre>
 *
 * @author Johan Camilo Garavito
 */
public final class NotasApp {

    /** Propiedad del sistema para indicar otro archivo de datos. */
    public static final String PROPIEDAD_ARCHIVO = "notasapp.datos";

    private NotasApp() {
    }

    /**
     * Inicia la aplicación.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("NotasApp necesita un entorno gráfico para ejecutarse.");
            System.exit(1);
        }

        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> reportarErrorInesperado(error));

        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            new VentanaPrincipal(crearControlador(archivoDatos())).iniciar();
        });
    }

    /**
     * Construye el controlador con todas sus dependencias.
     *
     * @param archivo archivo de datos
     * @return el controlador listo para usar
     */
    static ControladorNotas crearControlador(Path archivo) {
        ValidadorEstudiante validador = new ValidadorEstudiante();
        CalculadoraNotas calculadora = new CalculadoraNotas();
        RepositorioEstudiantes repositorio = new RepositorioArchivoTexto(archivo, validador);
        return new ControladorNotas(new RegistroEstudiantes(), validador, calculadora,
                repositorio, new ExportadorCsv(calculadora));
    }

    private static Path archivoDatos() {
        String personalizado = System.getProperty(PROPIEDAD_ARCHIVO);
        if (personalizado != null && !personalizado.isBlank()) {
            return Paths.get(personalizado.trim());
        }
        return Paths.get(System.getProperty("user.home"), "NotasApp_data", "notasapp.txt");
    }

    /**
     * Último recurso ante un error de programación: lo registra en la consola y
     * avisa al usuario en lugar de dejar la aplicación en un estado silencioso.
     */
    private static void reportarErrorInesperado(Throwable error) {
        error.printStackTrace();
        Runnable aviso = () -> JOptionPane.showMessageDialog(null,
                "Ocurrió un error inesperado: " + error
                        + "\n\nGuarda tu trabajo y reinicia la aplicación si algo no responde.",
                "NotasApp", JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread()) {
            aviso.run();
        } else {
            SwingUtilities.invokeLater(aviso);
        }
    }
}
