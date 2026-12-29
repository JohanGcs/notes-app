package servicio;

import java.util.regex.Pattern;

import modelo.Campo;
import modelo.Estudiante;
import modelo.ValidacionException;

/**
 * Valida y normaliza los datos de un estudiante antes de crearlo.
 *
 * <p>Reglas aplicadas:</p>
 * <ul>
 *   <li><b>Código:</b> obligatorio, de 1 a {@value #LONGITUD_MAXIMA_CODIGO} caracteres,
 *       solo letras sin tilde, dígitos y guiones.</li>
 *   <li><b>Nombre y apellido:</b> obligatorios, hasta {@value #LONGITUD_MAXIMA_NOMBRE}
 *       caracteres, letras de cualquier idioma (incluye tildes y ñ) separadas por un
 *       espacio, apóstrofo o guion. Los espacios repetidos se reducen a uno.</li>
 *   <li><b>Notas:</b> obligatorias, numéricas, entre
 *       {@value CalculadoraNotas#NOTA_MINIMA} y {@value CalculadoraNotas#NOTA_MAXIMA}.
 *       Se acepta punto o coma como separador decimal.</li>
 * </ul>
 *
 * <p>Estas reglas también impiden que un texto contenga el separador del archivo
 * de datos ({@code ;}), lo que protege la persistencia.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class ValidadorEstudiante {

    /** Longitud máxima del código. */
    public static final int LONGITUD_MAXIMA_CODIGO = 20;

    /** Longitud máxima del nombre y del apellido. */
    public static final int LONGITUD_MAXIMA_NOMBRE = 40;

    /** Letras ({@code \p{L}}) y marcas diacríticas, separadas por espacio, apóstrofo o guion. */
    private static final Pattern PATRON_NOMBRE =
            Pattern.compile("[\\p{L}\\p{M}]+(?:[ '\\-][\\p{L}\\p{M}]+)*");

    /** Letras ASCII, dígitos y guiones. */
    private static final Pattern PATRON_CODIGO = Pattern.compile("[A-Za-z0-9\\-]+");

    /**
     * Valida todos los datos y construye un estudiante normalizado. Los campos se
     * revisan en el orden del formulario, de modo que el error reportado es el
     * primero que el usuario ve.
     *
     * @param codigo      código escrito por el usuario
     * @param nombre      nombre escrito por el usuario
     * @param apellido    apellido escrito por el usuario
     * @param parcial1    nota del primer parcial como texto
     * @param parcial2    nota del segundo parcial como texto
     * @param examenFinal nota del examen final como texto
     * @return el estudiante con los textos normalizados
     * @throws ValidacionException si algún dato es inválido
     */
    public Estudiante crearEstudiante(String codigo, String nombre, String apellido,
                                      String parcial1, String parcial2, String examenFinal) {
        String codigoValido = validarCodigo(codigo);
        String nombreValido = validarNombre(nombre, Campo.NOMBRE);
        String apellidoValido = validarNombre(apellido, Campo.APELLIDO);
        double nota1 = convertirNota(parcial1, Campo.PARCIAL_1);
        double nota2 = convertirNota(parcial2, Campo.PARCIAL_2);
        double notaFinal = convertirNota(examenFinal, Campo.EXAMEN_FINAL);
        return new Estudiante(codigoValido, nombreValido, apellidoValido, nota1, nota2, notaFinal);
    }

    /**
     * Valida un código.
     *
     * @param codigo texto a validar; puede ser {@code null}
     * @return el código sin espacios laterales
     * @throws ValidacionException si el código es inválido
     */
    public String validarCodigo(String codigo) {
        String limpio = codigo == null ? "" : codigo.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException(Campo.CODIGO, "El código es obligatorio.");
        }
        if (limpio.length() > LONGITUD_MAXIMA_CODIGO) {
            throw new ValidacionException(Campo.CODIGO,
                    "El código admite máximo " + LONGITUD_MAXIMA_CODIGO + " caracteres.");
        }
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException(Campo.CODIGO,
                    "El código solo puede tener letras sin tilde, números y guiones.");
        }
        return limpio;
    }

    /**
     * Valida un nombre o un apellido.
     *
     * @param texto texto a validar; puede ser {@code null}
     * @param campo campo al que pertenece, para el mensaje de error
     * @return el texto sin espacios laterales y con espacios internos simples
     * @throws ValidacionException si el texto es inválido
     */
    public String validarNombre(String texto, Campo campo) {
        String limpio = texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
        String nombreCampo = capitalizar(campo.getDescripcion());
        if (limpio.isEmpty()) {
            throw new ValidacionException(campo, nombreCampo + " es obligatorio.");
        }
        if (limpio.length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ValidacionException(campo,
                    nombreCampo + " admite máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
        if (!PATRON_NOMBRE.matcher(limpio).matches()) {
            throw new ValidacionException(campo, nombreCampo + " solo puede contener letras.");
        }
        return limpio;
    }

    /**
     * Convierte un texto en una nota válida.
     *
     * @param texto texto a convertir; admite coma o punto decimal
     * @param campo campo al que pertenece, para el mensaje de error
     * @return la nota numérica
     * @throws ValidacionException si el texto no es un número o está fuera de rango
     */
    public double convertirNota(String texto, Campo campo) {
        String limpio = texto == null ? "" : texto.trim().replace(',', '.');
        String nombreCampo = capitalizar(campo.getDescripcion());
        if (limpio.isEmpty()) {
            throw new ValidacionException(campo, "La nota de " + campo.getDescripcion() + " es obligatoria.");
        }

        double nota;
        try {
            nota = Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo, nombreCampo + " debe ser un número, por ejemplo 3.5.");
        }

        if (Double.isNaN(nota) || nota < CalculadoraNotas.NOTA_MINIMA || nota > CalculadoraNotas.NOTA_MAXIMA) {
            throw new ValidacionException(campo, nombreCampo + " debe estar entre "
                    + CalculadoraNotas.NOTA_MINIMA + " y " + CalculadoraNotas.NOTA_MAXIMA + ".");
        }
        return nota;
    }

    /**
     * Pone en mayúscula la primera letra de un texto.
     *
     * @param texto texto no vacío
     * @return el texto con la inicial en mayúscula
     */
    private static String capitalizar(String texto) {
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
