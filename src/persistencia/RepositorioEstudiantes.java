package persistencia;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import modelo.Estudiante;

/**
 * Contrato de almacenamiento permanente de los estudiantes.
 *
 * <p>El resto de la aplicación depende de esta interfaz y no de una
 * implementación concreta, de modo que cambiar el archivo de texto por otro
 * medio (CSV, JSON, base de datos) no obliga a tocar la interfaz gráfica ni la
 * lógica de negocio.</p>
 *
 * @author Johan Camilo Garavito
 */
public interface RepositorioEstudiantes {

    /**
     * Lee todos los estudiantes almacenados. Si aún no existe almacenamiento,
     * devuelve un resultado vacío sin advertencias.
     *
     * @return los estudiantes leídos y las advertencias por datos descartados
     * @throws IOException si el almacenamiento existe pero no se puede leer
     */
    ResultadoCarga cargar() throws IOException;

    /**
     * Guarda la lista completa de estudiantes, reemplazando el contenido anterior.
     *
     * @param estudiantes estudiantes a guardar
     * @throws IOException si no se puede escribir
     */
    void guardar(List<Estudiante> estudiantes) throws IOException;

    /** @return la ubicación del almacenamiento, para mostrarla al usuario */
    Path getUbicacion();
}
