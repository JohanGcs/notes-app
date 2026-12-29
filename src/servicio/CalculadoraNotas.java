package servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

import modelo.EstadoAcademico;
import modelo.Estudiante;
import modelo.ResumenCurso;

/**
 * Reglas de cálculo de calificaciones.
 *
 * <p>La nota definitiva pondera el primer parcial al 35 %, el segundo parcial al
 * 35 % y el examen final al 30 %. El resultado se redondea a dos decimales
 * (redondeo comercial, {@link RoundingMode#HALF_UP}) para que el valor que se
 * muestra sea exactamente el que decide si el estudiante aprueba: así una
 * definitiva de {@code 2.995} se presenta como {@code 3.00} y aprueba. El
 * cálculo se hace con {@link BigDecimal} para que los errores de representación
 * binaria de {@code double} no alteren ese redondeo.</p>
 *
 * <p>La clase no tiene estado y es segura para usar desde varios hilos.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class CalculadoraNotas {

    /** Peso del primer parcial en la definitiva. */
    public static final double PESO_PARCIAL_1 = 0.35;

    /** Peso del segundo parcial en la definitiva. */
    public static final double PESO_PARCIAL_2 = 0.35;

    /** Peso del examen final en la definitiva. */
    public static final double PESO_EXAMEN_FINAL = 0.30;

    /** Nota mínima de la escala. */
    public static final double NOTA_MINIMA = 0.0;

    /** Nota máxima de la escala. */
    public static final double NOTA_MAXIMA = 5.0;

    /** Definitiva mínima para aprobar. */
    public static final double NOTA_APROBATORIA = 3.0;

    /** Decimales con los que se redondea la definitiva. */
    private static final int DECIMALES = 2;

    /**
     * Calcula la definitiva de un estudiante.
     *
     * @param estudiante el estudiante
     * @return la definitiva redondeada a dos decimales
     */
    public double calcularDefinitiva(Estudiante estudiante) {
        return calcularDefinitiva(estudiante.getParcial1(), estudiante.getParcial2(),
                estudiante.getExamenFinal());
    }

    /**
     * Calcula la definitiva a partir de tres notas sueltas. Se usa, por ejemplo,
     * para la vista previa del formulario antes de registrar al estudiante.
     *
     * @param parcial1    nota del primer parcial
     * @param parcial2    nota del segundo parcial
     * @param examenFinal nota del examen final
     * @return la definitiva redondeada a dos decimales
     */
    public double calcularDefinitiva(double parcial1, double parcial2, double examenFinal) {
        // Aritmética decimal exacta: con double, 4.0*0.35 + 3.5*0.35 + 4.5*0.30 da
        // 3.97499999... y se redondearía a 3.97 en lugar de 3.98.
        BigDecimal definitiva = decimal(parcial1).multiply(decimal(PESO_PARCIAL_1))
                .add(decimal(parcial2).multiply(decimal(PESO_PARCIAL_2)))
                .add(decimal(examenFinal).multiply(decimal(PESO_EXAMEN_FINAL)));
        return definitiva.setScale(DECIMALES, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Determina si una definitiva aprueba o reprueba.
     *
     * @param definitiva nota definitiva ya redondeada
     * @return el estado académico correspondiente
     */
    public EstadoAcademico determinarEstado(double definitiva) {
        return definitiva >= NOTA_APROBATORIA ? EstadoAcademico.APROBADO : EstadoAcademico.REPROBADO;
    }

    /**
     * Determina el estado académico de un estudiante.
     *
     * @param estudiante el estudiante
     * @return el estado académico según su definitiva
     */
    public EstadoAcademico determinarEstado(Estudiante estudiante) {
        return determinarEstado(calcularDefinitiva(estudiante));
    }

    /**
     * Calcula las estadísticas del curso.
     *
     * @param estudiantes estudiantes del curso; puede ser {@code null} o vacío
     * @return el resumen, o {@link ResumenCurso#VACIO} si no hay estudiantes
     */
    public ResumenCurso resumir(Collection<Estudiante> estudiantes) {
        if (estudiantes == null || estudiantes.isEmpty()) {
            return ResumenCurso.VACIO;
        }

        int aprobados = 0;
        double suma = 0.0;
        double maxima = Double.NEGATIVE_INFINITY;
        double minima = Double.POSITIVE_INFINITY;

        for (Estudiante estudiante : estudiantes) {
            double definitiva = calcularDefinitiva(estudiante);
            suma += definitiva;
            maxima = Math.max(maxima, definitiva);
            minima = Math.min(minima, definitiva);
            if (determinarEstado(definitiva) == EstadoAcademico.APROBADO) {
                aprobados++;
            }
        }

        int total = estudiantes.size();
        return new ResumenCurso(total, aprobados, total - aprobados,
                redondear(suma / total), maxima, minima);
    }

    /**
     * Redondea un valor a {@value #DECIMALES} decimales.
     *
     * @param valor valor a redondear
     * @return el valor redondeado
     */
    private static double redondear(double valor) {
        return decimal(valor).setScale(DECIMALES, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Convierte un {@code double} a {@link BigDecimal} usando su representación
     * decimal más corta, de modo que {@code 4.5} se convierta exactamente en 4.5.
     */
    private static BigDecimal decimal(double valor) {
        return BigDecimal.valueOf(valor);
    }
}
