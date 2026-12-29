package prueba;

import static prueba.Verificar.caso;
import static prueba.Verificar.iguales;

import java.util.List;

import modelo.EstadoAcademico;
import modelo.Estudiante;
import modelo.ResumenCurso;
import servicio.CalculadoraNotas;

/**
 * Pruebas de las reglas de cálculo de notas.
 *
 * @author Johan Camilo Garavito
 */
final class PruebaCalculadoraNotas {

    private PruebaCalculadoraNotas() {
    }

    static void ejecutar() {
        CalculadoraNotas calc = new CalculadoraNotas();

        caso("pondera 35 % / 35 % / 30 %", () ->
                iguales(3.8, calc.calcularDefinitiva(4.0, 3.0, 4.5)));

        caso("aritmética decimal exacta: 3.975 se redondea a 3.98", () ->
                iguales(3.98, calc.calcularDefinitiva(4.0, 3.5, 4.5)));

        caso("notas extremas dan 0 y 5", () -> {
            iguales(0.0, calc.calcularDefinitiva(0, 0, 0));
            iguales(5.0, calc.calcularDefinitiva(5, 5, 5));
        });

        caso("redondea a dos decimales con HALF_UP", () ->
                // 2.9 * 0.35 + 3.0 * 0.35 + 3.1 * 0.30 = 2.995 -> 3.00
                iguales(3.0, calc.calcularDefinitiva(2.9, 3.0, 3.1)));

        caso("3.0 aprueba y 2.99 reprueba", () -> {
            iguales(EstadoAcademico.APROBADO, calc.determinarEstado(3.0));
            iguales(EstadoAcademico.REPROBADO, calc.determinarEstado(2.99));
        });

        caso("promedio con aritmética decimal exacta: (2.50 + 2.53) / 2 = 2.52", () -> {
            ResumenCurso r = calc.resumir(List.of(
                    new Estudiante("A1", "Ana", "Ruiz", 2.5, 2.5, 2.5),
                    new Estudiante("B2", "Luis", "Paz", 2.53, 2.53, 2.53)));
            iguales(2.52, r.promedio());
        });

        caso("resumen de curso vacío", () -> {
            iguales(ResumenCurso.VACIO, calc.resumir(List.of()));
            iguales(ResumenCurso.VACIO, calc.resumir(null));
        });

        caso("resumen calcula promedio, extremos y aprobados", () -> {
            ResumenCurso r = calc.resumir(List.of(
                    new Estudiante("A1", "Ana", "Ruiz", 5, 5, 5),
                    new Estudiante("B2", "Luis", "Paz", 2, 2, 2),
                    new Estudiante("C3", "Eva", "Gil", 3, 3, 3)));
            iguales(3, r.total());
            iguales(2, r.aprobados());
            iguales(1, r.reprobados());
            iguales(3.33, r.promedio());
            iguales(5.0, r.notaMaxima());
            iguales(2.0, r.notaMinima());
        });
    }
}
