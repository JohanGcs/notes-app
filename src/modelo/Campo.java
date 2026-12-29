package modelo;

/**
 * Campos del formulario de un estudiante.
 *
 * <p>Las excepciones de validación indican qué campo falló para que la interfaz
 * pueda resaltarlo y devolverle el foco.</p>
 *
 * @author Johan Camilo Garavito
 */
public enum Campo {

    /** Código institucional. */
    CODIGO("código"),

    /** Nombre o nombres. */
    NOMBRE("nombre"),

    /** Apellido o apellidos. */
    APELLIDO("apellido"),

    /** Nota del primer parcial. */
    PARCIAL_1("parcial 1"),

    /** Nota del segundo parcial. */
    PARCIAL_2("parcial 2"),

    /** Nota del examen final. */
    EXAMEN_FINAL("examen final"),

    /** Error que no corresponde a un campo concreto. */
    GENERAL("registro");

    /** Nombre del campo en minúsculas, para componer mensajes. */
    private final String descripcion;

    Campo(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return el nombre del campo para usar dentro de un mensaje */
    public String getDescripcion() {
        return descripcion;
    }
}
