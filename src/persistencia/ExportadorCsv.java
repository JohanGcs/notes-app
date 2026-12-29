package persistencia;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import modelo.Estudiante;
import servicio.CalculadoraNotas;
import util.Formato;

/**
 * Exporta el listado de estudiantes, con su definitiva y su estado, a un archivo
 * CSV listo para abrir en Excel o en Google Sheets.
 *
 * <p>Se usa punto y coma como separador y una marca BOM UTF-8 al inicio: es la
 * combinación que Excel en español reconoce sin asistente de importación y que
 * conserva las tildes.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class ExportadorCsv {

    /** Marca de orden de bytes que indica a Excel que el archivo es UTF-8. */
    private static final String BOM = "\uFEFF";

    /** Calculadora usada para la definitiva y el estado. */
    private final CalculadoraNotas calculadora;

    /**
     * Crea el exportador.
     *
     * @param calculadora calculadora de definitivas
     */
    public ExportadorCsv(CalculadoraNotas calculadora) {
        this.calculadora = Objects.requireNonNull(calculadora, "calculadora");
    }

    /**
     * Escribe el CSV, reemplazando el archivo si ya existía.
     *
     * @param estudiantes estudiantes a exportar
     * @param destino     archivo de destino
     * @throws IOException si no se puede escribir
     */
    public void exportar(List<Estudiante> estudiantes, Path destino) throws IOException {
        Objects.requireNonNull(estudiantes, "estudiantes");
        Objects.requireNonNull(destino, "destino");
        try (BufferedWriter escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            escritor.write(BOM);
            escritor.write("Código;Nombre;Apellido;Parcial 1;Parcial 2;Examen final;Definitiva;Estado");
            escritor.newLine();
            for (Estudiante e : estudiantes) {
                double definitiva = calculadora.calcularDefinitiva(e);
                escritor.write(String.join(";",
                        celda(e.getCodigo()),
                        celda(e.getNombre()),
                        celda(e.getApellido()),
                        Formato.nota(e.getParcial1()),
                        Formato.nota(e.getParcial2()),
                        Formato.nota(e.getExamenFinal()),
                        Formato.nota(definitiva),
                        calculadora.determinarEstado(definitiva).getEtiqueta()));
                escritor.newLine();
            }
        }
    }

    /**
     * Escapa un texto según RFC 4180 si contiene el separador, comillas o saltos
     * de línea. También antepone un apóstrofo a los textos que empiezan por
     * {@code = + - @} para que Excel no los interprete como fórmulas.
     *
     * @param texto texto de la celda
     * @return el texto seguro para el CSV
     */
    static String celda(String texto) {
        String valor = texto == null ? "" : texto;
        if (!valor.isEmpty() && "=+-@".indexOf(valor.charAt(0)) >= 0) {
            valor = "'" + valor;
        }
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            valor = "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
