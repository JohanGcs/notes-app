package modelo;

import java.util.Locale;
import java.util.Objects;

/**
 * Entidad inmutable que representa a un estudiante y sus tres calificaciones.
 *
 * <p>La clase no valida reglas de negocio (rango de notas, formato del código):
 * esa responsabilidad pertenece a {@code servicio.ValidadorEstudiante}, que es la
 * única vía recomendada para construir estudiantes a partir de datos externos.
 * Aquí solo se garantiza que ningún texto sea {@code null}.</p>
 *
 * <p>La nota definitiva no se almacena: se calcula bajo demanda con
 * {@code servicio.CalculadoraNotas}, de modo que nunca puede quedar
 * desincronizada respecto a las notas parciales.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class Estudiante {

    /** Código institucional, único dentro del registro (sin distinguir mayúsculas). */
    private final String codigo;

    /** Nombre o nombres del estudiante. */
    private final String nombre;

    /** Apellido o apellidos del estudiante. */
    private final String apellido;

    /** Nota del primer parcial, en escala 0.0 a 5.0. */
    private final double parcial1;

    /** Nota del segundo parcial, en escala 0.0 a 5.0. */
    private final double parcial2;

    /** Nota del examen final, en escala 0.0 a 5.0. */
    private final double examenFinal;

    /**
     * Crea un estudiante con todos sus datos.
     *
     * @param codigo      código institucional
     * @param nombre      nombre o nombres
     * @param apellido    apellido o apellidos
     * @param parcial1    nota del primer parcial
     * @param parcial2    nota del segundo parcial
     * @param examenFinal nota del examen final
     * @throws NullPointerException si algún texto es {@code null}
     */
    public Estudiante(String codigo, String nombre, String apellido,
                      double parcial1, double parcial2, double examenFinal) {
        this.codigo = Objects.requireNonNull(codigo, "codigo");
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.apellido = Objects.requireNonNull(apellido, "apellido");
        this.parcial1 = parcial1;
        this.parcial2 = parcial2;
        this.examenFinal = examenFinal;
    }

    /** @return el código institucional tal como fue registrado */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve la clave de unicidad del estudiante: el código en mayúsculas.
     * Dos estudiantes con códigos {@code "ab12"} y {@code "AB12"} se consideran
     * el mismo registro.
     *
     * @return el código normalizado para comparaciones
     */
    public String getClave() {
        return claveDe(codigo);
    }

    /** @return el nombre o nombres */
    public String getNombre() {
        return nombre;
    }

    /** @return el apellido o apellidos */
    public String getApellido() {
        return apellido;
    }

    /** @return el nombre seguido del apellido, separados por un espacio */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /** @return la nota del primer parcial */
    public double getParcial1() {
        return parcial1;
    }

    /** @return la nota del segundo parcial */
    public double getParcial2() {
        return parcial2;
    }

    /** @return la nota del examen final */
    public double getExamenFinal() {
        return examenFinal;
    }

    /**
     * Normaliza un código para usarlo como clave de búsqueda.
     *
     * @param codigo código tal como lo escribe el usuario
     * @return el código sin espacios laterales y en mayúsculas
     */
    public static String claveDe(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Estudiante)) {
            return false;
        }
        Estudiante e = (Estudiante) otro;
        return Double.compare(parcial1, e.parcial1) == 0
                && Double.compare(parcial2, e.parcial2) == 0
                && Double.compare(examenFinal, e.examenFinal) == 0
                && codigo.equals(e.codigo)
                && nombre.equals(e.nombre)
                && apellido.equals(e.apellido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, apellido, parcial1, parcial2, examenFinal);
    }

    @Override
    public String toString() {
        return "Estudiante[" + codigo + ", " + getNombreCompleto() + "]";
    }
}
