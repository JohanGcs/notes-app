package modelo;

/**
 * Estadísticas agregadas del curso, calculadas sobre las notas definitivas.
 *
 * <p>Con un curso vacío todas las cifras valen cero.</p>
 *
 * @param total      número de estudiantes registrados
 * @param aprobados  estudiantes con estado {@link EstadoAcademico#APROBADO}
 * @param reprobados estudiantes con estado {@link EstadoAcademico#REPROBADO}
 * @param promedio   promedio de las definitivas
 * @param notaMaxima definitiva más alta
 * @param notaMinima definitiva más baja
 * @author Johan Camilo Garavito
 */
public record ResumenCurso(int total, int aprobados, int reprobados,
                           double promedio, double notaMaxima, double notaMinima) {

    /** Resumen de un curso sin estudiantes. */
    public static final ResumenCurso VACIO = new ResumenCurso(0, 0, 0, 0.0, 0.0, 0.0);

    /** @return {@code true} si no hay estudiantes registrados */
    public boolean estaVacio() {
        return total == 0;
    }

    /**
     * Calcula el porcentaje de aprobación.
     *
     * @return porcentaje entre 0 y 100, o 0 si el curso está vacío
     */
    public double porcentajeAprobacion() {
        return total == 0 ? 0.0 : aprobados * 100.0 / total;
    }
}
