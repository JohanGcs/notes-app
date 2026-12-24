package Kernel;

import java.util.List;

// Programa: Reglas de calculo de notas
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class ServicioNotas {
    private static final double PESO_PARCIAL = 0.35;
    private static final double PESO_FINAL = 0.30;

    public double calcularDefinitiva(Estudiante estudiante) {
        return estudiante.getParcial1() * PESO_PARCIAL
                + estudiante.getParcial2() * PESO_PARCIAL
                + estudiante.getExamenFinal() * PESO_FINAL;
    }

    public double calcularPromedio(List<Estudiante> estudiantes) {
        if (estudiantes == null || estudiantes.isEmpty()) {
            return 0.0;
        }

        double suma = 0.0;
        for (Estudiante estudiante : estudiantes) {
            suma += estudiante.getDefinitiva();
        }

        return suma / estudiantes.size();
    }
}

