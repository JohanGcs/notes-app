package persistencia;

import java.util.List;

import modelo.Estudiante;

/**
 * Resultado de leer el almacenamiento: los estudiantes válidos y una
 * advertencia por cada línea que se tuvo que descartar.
 *
 * @param estudiantes estudiantes leídos correctamente, en el orden del archivo
 * @param advertencias descripciones legibles de las líneas descartadas
 * @author Johan Camilo Garavito
 */
public record ResultadoCarga(List<Estudiante> estudiantes, List<String> advertencias) {

    /**
     * Crea el resultado guardando copias inmodificables de las listas.
     *
     * @param estudiantes  estudiantes leídos
     * @param advertencias advertencias de carga
     */
    public ResultadoCarga {
        estudiantes = List.copyOf(estudiantes);
        advertencias = List.copyOf(advertencias);
    }

    /** @return un resultado sin estudiantes ni advertencias */
    public static ResultadoCarga vacio() {
        return new ResultadoCarga(List.of(), List.of());
    }

    /** @return {@code true} si alguna línea fue descartada */
    public boolean tieneAdvertencias() {
        return !advertencias.isEmpty();
    }
}
