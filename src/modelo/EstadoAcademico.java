package modelo;

/**
 * Resultado académico de un estudiante según su nota definitiva.
 *
 * @author Johan Camilo Garavito
 */
public enum EstadoAcademico {

    /** La definitiva alcanza o supera la nota aprobatoria. */
    APROBADO("Aprobado"),

    /** La definitiva está por debajo de la nota aprobatoria. */
    REPROBADO("Reprobado");

    /** Texto legible para mostrar en la interfaz y en reportes. */
    private final String etiqueta;

    EstadoAcademico(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return el texto legible del estado, por ejemplo {@code "Aprobado"} */
    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
