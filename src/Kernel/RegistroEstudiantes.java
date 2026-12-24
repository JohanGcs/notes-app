package Kernel;

import java.util.ArrayList;
import java.util.List;

// Programa: Registro en memoria de estudiantes
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class RegistroEstudiantes {
    private final List<Estudiante> estudiantes = new ArrayList<>();

    public List<Estudiante> getEstudiantes() {
        return new ArrayList<>(estudiantes);
    }

    public void setEstudiantes(List<Estudiante> nuevos) {
        estudiantes.clear();
        if (nuevos != null) {
            estudiantes.addAll(nuevos);
        }
    }

    public void agregar(Estudiante estudiante) {
        estudiantes.add(estudiante);
    }

    public void actualizar(int index, Estudiante estudiante) {
        estudiantes.set(index, estudiante);
    }

    public void eliminar(int index) {
        estudiantes.remove(index);
    }

    public boolean existeCodigo(String codigo) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }
}

