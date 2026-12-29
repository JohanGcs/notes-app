package persistencia;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import modelo.Estudiante;
import modelo.ValidacionException;
import servicio.ValidadorEstudiante;

/**
 * Repositorio que guarda los estudiantes en un archivo de texto plano UTF-8,
 * una línea por estudiante:
 *
 * <pre>
 * # comentario (se ignora al leer)
 * codigo;nombre;apellido;parcial1;parcial2;examenFinal
 * </pre>
 *
 * <p>Características de robustez:</p>
 * <ul>
 *   <li><b>Escritura atómica:</b> se escribe primero un archivo temporal en la
 *       misma carpeta y luego se reemplaza el original. Si el programa se cierra
 *       a mitad del guardado, el archivo anterior queda intacto.</li>
 *   <li><b>Lectura tolerante:</b> cada línea se valida con las mismas reglas del
 *       formulario. Las líneas dañadas o con código repetido se descartan y se
 *       reportan como advertencias, sin perder el resto de los datos.</li>
 *   <li><b>Compatibilidad:</b> lee los archivos de la versión anterior de la
 *       aplicación, que tenían el mismo formato sin encabezado. Si el archivo no
 *       es UTF-8 válido se reintenta con ISO-8859-1.</li>
 * </ul>
 *
 * @author Johan Camilo Garavito
 */
public final class RepositorioArchivoTexto implements RepositorioEstudiantes {

    /** Separador de columnas. Los validadores impiden que aparezca en los datos. */
    static final String SEPARADOR = ";";

    /** Prefijo de las líneas de comentario. */
    private static final String COMENTARIO = "#";

    /** Marca de orden de bytes que algunos editores escriben al inicio de un archivo UTF-8. */
    private static final String BOM = "\uFEFF";

    /** Número de columnas de cada línea de datos. */
    private static final int COLUMNAS = 6;

    /** Archivo de datos. */
    private final Path archivo;

    /** Validador usado para revisar cada línea leída. */
    private final ValidadorEstudiante validador;

    /**
     * Crea el repositorio sobre un archivo. El archivo y sus carpetas se crean
     * al guardar por primera vez.
     *
     * @param archivo   ruta del archivo de datos
     * @param validador validador para revisar los datos leídos
     */
    public RepositorioArchivoTexto(Path archivo, ValidadorEstudiante validador) {
        this.archivo = Objects.requireNonNull(archivo, "archivo").toAbsolutePath();
        this.validador = Objects.requireNonNull(validador, "validador");
    }

    @Override
    public Path getUbicacion() {
        return archivo;
    }

    @Override
    public ResultadoCarga cargar() throws IOException {
        if (!Files.exists(archivo)) {
            return ResultadoCarga.vacio();
        }

        List<String> lineas = leerLineas();
        List<Estudiante> estudiantes = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();
        Set<String> claves = new HashSet<>();

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (i == 0 && linea.startsWith(BOM)) {
                linea = linea.substring(1); // Editores como el Bloc de notas agregan una marca BOM.
            }
            linea = linea.trim();
            int numeroLinea = i + 1;
            if (linea.isEmpty() || linea.startsWith(COMENTARIO)) {
                continue;
            }

            String[] partes = linea.split(SEPARADOR, -1);
            if (partes.length != COLUMNAS) {
                advertencias.add("Línea " + numeroLinea + ": se esperaban " + COLUMNAS
                        + " columnas y hay " + partes.length + ".");
                continue;
            }

            try {
                Estudiante estudiante = validador.crearEstudiante(
                        partes[0], partes[1], partes[2], partes[3], partes[4], partes[5]);
                if (claves.add(estudiante.getClave())) {
                    estudiantes.add(estudiante);
                } else {
                    advertencias.add("Línea " + numeroLinea + ": el código "
                            + estudiante.getCodigo() + " está repetido.");
                }
            } catch (ValidacionException e) {
                advertencias.add("Línea " + numeroLinea + ": " + e.getMessage());
            }
        }

        return new ResultadoCarga(estudiantes, advertencias);
    }

    @Override
    public void guardar(List<Estudiante> estudiantes) throws IOException {
        Objects.requireNonNull(estudiantes, "estudiantes");
        Path carpeta = archivo.getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }

        Path temporal = Files.createTempFile(carpeta, "notasapp-", ".tmp");
        try {
            try (BufferedWriter escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                escritor.write(COMENTARIO + " NotasApp - registro de estudiantes (UTF-8)");
                escritor.newLine();
                escritor.write(COMENTARIO + " codigo;nombre;apellido;parcial1;parcial2;examenFinal");
                escritor.newLine();
                for (Estudiante estudiante : estudiantes) {
                    escritor.write(formatearLinea(estudiante));
                    escritor.newLine();
                }
            }
            reemplazar(temporal);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /**
     * Lee el archivo como UTF-8 y, si no lo es, como ISO-8859-1 (que acepta
     * cualquier secuencia de bytes).
     *
     * @return las líneas del archivo
     * @throws IOException si el archivo no se puede leer
     */
    private List<String> leerLineas() throws IOException {
        try {
            return Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            return Files.readAllLines(archivo, StandardCharsets.ISO_8859_1);
        }
    }

    /**
     * Mueve el temporal sobre el archivo definitivo, de forma atómica si el
     * sistema de archivos lo permite.
     *
     * @param temporal archivo temporal ya escrito y cerrado
     * @throws IOException si no se puede mover
     */
    private void reemplazar(Path temporal) throws IOException {
        try {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Convierte un estudiante en una línea del archivo. Las notas se escriben con
     * punto decimal, independiente de la configuración regional del equipo.
     *
     * @param estudiante el estudiante
     * @return la línea sin salto final
     */
    private static String formatearLinea(Estudiante estudiante) {
        return String.join(SEPARADOR,
                estudiante.getCodigo(),
                estudiante.getNombre(),
                estudiante.getApellido(),
                formatearNota(estudiante.getParcial1()),
                formatearNota(estudiante.getParcial2()),
                formatearNota(estudiante.getExamenFinal()));
    }

    /**
     * {@link Double#toString(double)} no depende de la configuración regional y
     * conserva la precisión completa, de modo que leer y volver a guardar un
     * archivo no altera las notas.
     */
    private static String formatearNota(double nota) {
        return Double.toString(nota);
    }
}
