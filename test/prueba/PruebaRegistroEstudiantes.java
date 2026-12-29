package prueba;

import static prueba.Verificar.caso;
import static prueba.Verificar.iguales;
import static prueba.Verificar.lanza;
import static prueba.Verificar.verdadero;

import java.util.Arrays;
import java.util.List;

import modelo.Campo;
import modelo.Estudiante;
import modelo.ValidacionException;
import servicio.RegistroEstudiantes;

/**
 * Pruebas del registro en memoria.
 *
 * @author Johan Camilo Garavito
 */
final class PruebaRegistroEstudiantes {

    private PruebaRegistroEstudiantes() {
    }

    private static Estudiante est(String codigo, String nombre) {
        return new Estudiante(codigo, nombre, "Prueba", 3, 3, 3);
    }

    static void ejecutar() {
        caso("agrega conservando el orden", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("B", "Beto"));
            r.agregar(est("A", "Ana"));
            iguales("B", r.listar().get(0).getCodigo());
            iguales(2, r.tamano());
        });

        caso("rechaza códigos duplicados sin distinguir mayúsculas", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("ab1", "Ana"));
            ValidacionException e = lanza(ValidacionException.class, () -> r.agregar(est("AB1", "Otra")));
            iguales(Campo.CODIGO, e.getCampo());
        });

        caso("actualiza en la misma posición y permite cambiar el código", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("A", "Ana"));
            r.agregar(est("B", "Beto"));
            r.agregar(est("C", "Caro"));
            r.actualizar("b", est("Z", "Beto"));
            iguales("Z", r.listar().get(1).getCodigo());
            verdadero(!r.existeCodigo("B"), "el código anterior debería desaparecer");
        });

        caso("actualizar no puede robar el código de otro", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("A", "Ana"));
            r.agregar(est("B", "Beto"));
            lanza(ValidacionException.class, () -> r.actualizar("B", est("a", "Beto")));
        });

        caso("actualizar un estudiante inexistente falla", () ->
                iguales(Campo.GENERAL, lanza(ValidacionException.class,
                        () -> new RegistroEstudiantes().actualizar("X", est("X", "Xime"))).getCampo()));

        caso("eliminar por código", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("A", "Ana"));
            verdadero(r.eliminar("a"), "debería eliminar");
            verdadero(!r.eliminar("a"), "no debería eliminar dos veces");
            verdadero(r.estaVacio(), "debería quedar vacío");
        });

        caso("reemplazarTodos descarta duplicados y nulos", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            int descartados = r.reemplazarTodos(Arrays.asList(est("A", "Ana"), null, est("a", "Otra")));
            iguales(2, descartados);
            iguales(1, r.tamano());
        });

        caso("listar devuelve una copia inmodificable", () -> {
            RegistroEstudiantes r = new RegistroEstudiantes();
            r.agregar(est("A", "Ana"));
            List<Estudiante> lista = r.listar();
            lanza(UnsupportedOperationException.class, () -> lista.add(est("B", "Beto")));
        });
    }
}
