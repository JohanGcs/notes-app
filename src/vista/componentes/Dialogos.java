package vista.componentes;

import java.awt.Component;

import javax.swing.JOptionPane;

/**
 * Diálogos estándar de la aplicación con textos en español.
 *
 * @author Johan Camilo Garavito
 */
public final class Dialogos {

    /** Respuesta del diálogo de cambios sin guardar. */
    public enum Respuesta {
        /** Guardar y continuar. */
        GUARDAR,
        /** Continuar sin guardar. */
        DESCARTAR,
        /** No hacer nada. */
        CANCELAR
    }

    private Dialogos() {
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param padre   ventana sobre la que se centra
     * @param titulo  título del diálogo
     * @param mensaje texto del mensaje
     */
    public static void error(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra una advertencia.
     *
     * @param padre   ventana sobre la que se centra
     * @param titulo  título del diálogo
     * @param mensaje texto del mensaje
     */
    public static void advertencia(Component padre, String titulo, Object mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Pide confirmación para una acción.
     *
     * @param padre        ventana sobre la que se centra
     * @param titulo       título del diálogo
     * @param mensaje      pregunta
     * @param textoAceptar texto del botón que confirma, por ejemplo "Eliminar"
     * @return {@code true} si el usuario confirma
     */
    public static boolean confirmar(Component padre, String titulo, String mensaje, String textoAceptar) {
        Object[] opciones = {textoAceptar, "Cancelar"};
        int eleccion = JOptionPane.showOptionDialog(padre, mensaje, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[1]);
        return eleccion == 0;
    }

    /**
     * Pregunta qué hacer con los cambios sin guardar.
     *
     * @param padre   ventana sobre la que se centra
     * @param mensaje explicación de lo que va a ocurrir
     * @return la decisión del usuario; cerrar el diálogo equivale a cancelar
     */
    public static Respuesta preguntarCambios(Component padre, String mensaje) {
        Object[] opciones = {"Guardar", "No guardar", "Cancelar"};
        int eleccion = JOptionPane.showOptionDialog(padre, mensaje, "Cambios sin guardar",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
        return switch (eleccion) {
            case 0 -> Respuesta.GUARDAR;
            case 1 -> Respuesta.DESCARTAR;
            default -> Respuesta.CANCELAR;
        };
    }
}
