package servicio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import modelo.Campo;
import modelo.Estudiante;
import modelo.ValidacionException;

/**
 * Registro en memoria de los estudiantes del curso.
 *
 * <p>Conserva el orden de inserción y garantiza que no existan dos estudiantes
 * con el mismo código (comparando sin distinguir mayúsculas). Las operaciones
 * identifican a los estudiantes por código, nunca por posición, para que sigan
 * siendo correctas aunque la tabla de la interfaz esté ordenada o filtrada.</p>
 *
 * <p>No es seguro para varios hilos: está pensado para usarse desde el hilo de
 * eventos de Swing.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class RegistroEstudiantes {

    /** Estudiantes en orden de inserción. */
    private final List<Estudiante> estudiantes = new ArrayList<>();

    /**
     * Agrega un estudiante nuevo al final del registro.
     *
     * @param estudiante el estudiante a agregar
     * @throws ValidacionException si ya existe un estudiante con el mismo código
     */
    public void agregar(Estudiante estudiante) {
        Objects.requireNonNull(estudiante, "estudiante");
        if (indiceDe(estudiante.getClave()) >= 0) {
            throw codigoDuplicado(estudiante.getCodigo());
        }
        estudiantes.add(estudiante);
    }

    /**
     * Reemplaza un estudiante existente conservando su posición. El código puede
     * cambiar, siempre que el nuevo no pertenezca a otro estudiante.
     *
     * @param codigoOriginal código del estudiante a reemplazar
     * @param actualizado    datos nuevos del estudiante
     * @throws ValidacionException si el original no existe o el código nuevo está ocupado
     */
    public void actualizar(String codigoOriginal, Estudiante actualizado) {
        Objects.requireNonNull(actualizado, "actualizado");
        int indice = indiceDe(Estudiante.claveDe(codigoOriginal));
        if (indice < 0) {
            throw new ValidacionException(Campo.GENERAL,
                    "El estudiante " + codigoOriginal + " ya no existe en el registro.");
        }
        int indiceOcupado = indiceDe(actualizado.getClave());
        if (indiceOcupado >= 0 && indiceOcupado != indice) {
            throw codigoDuplicado(actualizado.getCodigo());
        }
        estudiantes.set(indice, actualizado);
    }

    /**
     * Elimina un estudiante.
     *
     * @param codigo código del estudiante
     * @return {@code true} si existía y fue eliminado
     */
    public boolean eliminar(String codigo) {
        int indice = indiceDe(Estudiante.claveDe(codigo));
        if (indice < 0) {
            return false;
        }
        estudiantes.remove(indice);
        return true;
    }

    /**
     * Busca un estudiante por código.
     *
     * @param codigo código a buscar, sin distinguir mayúsculas
     * @return el estudiante, o vacío si no existe
     */
    public Optional<Estudiante> buscar(String codigo) {
        int indice = indiceDe(Estudiante.claveDe(codigo));
        return indice < 0 ? Optional.empty() : Optional.of(estudiantes.get(indice));
    }

    /**
     * Indica si un código ya está registrado.
     *
     * @param codigo código a consultar, sin distinguir mayúsculas
     * @return {@code true} si existe un estudiante con ese código
     */
    public boolean existeCodigo(String codigo) {
        return indiceDe(Estudiante.claveDe(codigo)) >= 0;
    }

    /**
     * Sustituye todo el contenido del registro. Si la colección trae códigos
     * repetidos se conserva la primera aparición.
     *
     * @param nuevos estudiantes que pasan a formar el registro; {@code null} lo vacía
     * @return cuántos estudiantes se descartaron por código repetido
     */
    public int reemplazarTodos(Collection<Estudiante> nuevos) {
        estudiantes.clear();
        if (nuevos == null) {
            return 0;
        }
        Set<String> claves = new HashSet<>();
        int descartados = 0;
        for (Estudiante estudiante : nuevos) {
            if (estudiante != null && claves.add(estudiante.getClave())) {
                estudiantes.add(estudiante);
            } else {
                descartados++;
            }
        }
        return descartados;
    }

    /** @return copia inmodificable de los estudiantes, en orden de inserción */
    public List<Estudiante> listar() {
        return Collections.unmodifiableList(new ArrayList<>(estudiantes));
    }

    /** @return número de estudiantes registrados */
    public int tamano() {
        return estudiantes.size();
    }

    /** @return {@code true} si no hay estudiantes */
    public boolean estaVacio() {
        return estudiantes.isEmpty();
    }

    /**
     * Busca la posición de un estudiante por su clave.
     *
     * @param clave código ya normalizado con {@link Estudiante#claveDe(String)}
     * @return la posición, o {@code -1} si no existe
     */
    private int indiceDe(String clave) {
        for (int i = 0; i < estudiantes.size(); i++) {
            if (estudiantes.get(i).getClave().equals(clave)) {
                return i;
            }
        }
        return -1;
    }

    private static ValidacionException codigoDuplicado(String codigo) {
        return new ValidacionException(Campo.CODIGO,
                "Ya existe un estudiante con el código " + codigo + ".");
    }
}
