package util;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Utilidades de formato y normalización de texto compartidas por la interfaz y
 * los exportadores.
 *
 * @author Johan Camilo Garavito
 */
public final class Formato {

    private Formato() {
    }

    /**
     * Da formato a una nota con dos decimales y punto decimal.
     *
     * @param nota la nota
     * @return la nota formateada, por ejemplo {@code "3.85"}
     */
    public static String nota(double nota) {
        return String.format(Locale.ROOT, "%.2f", nota);
    }

    /**
     * Da formato a un porcentaje sin decimales.
     *
     * @param porcentaje valor entre 0 y 100
     * @return el porcentaje formateado, por ejemplo {@code "75 %"}
     */
    public static String porcentaje(double porcentaje) {
        return String.format(Locale.ROOT, "%.0f %%", porcentaje);
    }

    /**
     * Prepara un texto para búsquedas: minúsculas y sin tildes, de modo que
     * {@code "Muñoz"} coincida con {@code "munoz"} y {@code "José"} con {@code "jose"}.
     *
     * @param texto texto a normalizar; puede ser {@code null}
     * @return el texto normalizado, nunca {@code null}
     */
    public static String paraBusqueda(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }

    /**
     * Obtiene las iniciales de un nombre y un apellido, por ejemplo {@code "JG"}.
     *
     * @param nombre   nombre de la persona
     * @param apellido apellido de la persona
     * @return hasta dos letras mayúsculas
     */
    public static String iniciales(String nombre, String apellido) {
        StringBuilder iniciales = new StringBuilder(2);
        if (nombre != null && !nombre.isBlank()) {
            iniciales.appendCodePoint(nombre.trim().codePointAt(0));
        }
        if (apellido != null && !apellido.isBlank()) {
            iniciales.appendCodePoint(apellido.trim().codePointAt(0));
        }
        return iniciales.toString().toUpperCase(Locale.ROOT);
    }
}
