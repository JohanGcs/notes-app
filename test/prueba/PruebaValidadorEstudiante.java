package prueba;

import static prueba.Verificar.caso;
import static prueba.Verificar.iguales;
import static prueba.Verificar.lanza;

import modelo.Campo;
import modelo.Estudiante;
import modelo.ValidacionException;
import servicio.ValidadorEstudiante;

/**
 * Pruebas de validación y normalización de datos.
 *
 * @author Johan Camilo Garavito
 */
final class PruebaValidadorEstudiante {

    private PruebaValidadorEstudiante() {
    }

    static void ejecutar() {
        ValidadorEstudiante v = new ValidadorEstudiante();

        caso("acepta tildes, ñ, guiones y apóstrofos", () -> {
            iguales("José Ñúñez", v.validarNombre("José Ñúñez", Campo.NOMBRE));
            iguales("Pérez-O'Neil", v.validarNombre("Pérez-O'Neil", Campo.APELLIDO));
        });

        caso("normaliza espacios repetidos", () ->
                iguales("Ana María", v.validarNombre("  Ana    María ", Campo.NOMBRE)));

        caso("rechaza números, símbolos y el separador ;", () -> {
            lanza(ValidacionException.class, () -> v.validarNombre("Ana2", Campo.NOMBRE));
            lanza(ValidacionException.class, () -> v.validarNombre("Ana;Ruiz", Campo.NOMBRE));
            lanza(ValidacionException.class, () -> v.validarCodigo("A;1"));
        });

        caso("campos vacíos indican el campo que falló", () -> {
            iguales(Campo.CODIGO, lanza(ValidacionException.class, () -> v.validarCodigo("  ")).getCampo());
            iguales(Campo.APELLIDO,
                    lanza(ValidacionException.class, () -> v.validarNombre(null, Campo.APELLIDO)).getCampo());
        });

        caso("código demasiado largo", () ->
                lanza(ValidacionException.class, () -> v.validarCodigo("1".repeat(21))));

        caso("notas con coma o punto decimal", () -> {
            iguales(3.5, v.convertirNota("3,5", Campo.PARCIAL_1));
            iguales(4.25, v.convertirNota(" 4.25 ", Campo.PARCIAL_2));
        });

        caso("notas fuera de rango o no numéricas", () -> {
            lanza(ValidacionException.class, () -> v.convertirNota("5.1", Campo.PARCIAL_1));
            lanza(ValidacionException.class, () -> v.convertirNota("-0.1", Campo.PARCIAL_1));
            lanza(ValidacionException.class, () -> v.convertirNota("NaN", Campo.PARCIAL_1));
            lanza(ValidacionException.class, () -> v.convertirNota("abc", Campo.PARCIAL_1));
            lanza(ValidacionException.class, () -> v.convertirNota("", Campo.PARCIAL_1));
        });

        caso("crearEstudiante reporta el primer campo inválido", () -> {
            ValidacionException e = lanza(ValidacionException.class,
                    () -> v.crearEstudiante("A1", "Ana", "Ruiz", "4", "9", "x"));
            iguales(Campo.PARCIAL_2, e.getCampo());
        });

        caso("crearEstudiante devuelve datos normalizados", () -> {
            Estudiante e = v.crearEstudiante(" a1 ", " Ana ", "Ruiz", "4", "3,5", "5");
            iguales(new Estudiante("a1", "Ana", "Ruiz", 4.0, 3.5, 5.0), e);
            iguales("A1", e.getClave());
        });
    }
}
