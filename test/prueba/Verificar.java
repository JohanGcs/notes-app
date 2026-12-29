package prueba;

import java.util.Objects;

/**
 * Mini marco de pruebas sin dependencias externas: registra casos, compara
 * resultados y lleva la cuenta de aciertos y fallos.
 *
 * @author Johan Camilo Garavito
 */
public final class Verificar {

    /** Bloque de código de un caso de prueba. */
    @FunctionalInterface
    public interface Caso {
        /**
         * Ejecuta el caso.
         *
         * @throws Exception cualquier error se considera un fallo
         */
        void ejecutar() throws Exception;
    }

    private static int aprobados;
    private static int fallidos;

    private Verificar() {
    }

    /**
     * Ejecuta un caso y muestra su resultado.
     *
     * @param nombre descripción del caso
     * @param caso   código del caso
     */
    public static void caso(String nombre, Caso caso) {
        try {
            caso.ejecutar();
            aprobados++;
            System.out.println("  [OK]    " + nombre);
        } catch (Throwable error) {
            fallidos++;
            System.out.println("  [FALLA] " + nombre + " -> " + error);
        }
    }

    /**
     * @param condicion condición que debe cumplirse
     * @param mensaje   descripción si no se cumple
     */
    public static void verdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * @param esperado valor esperado
     * @param obtenido valor obtenido
     */
    public static void iguales(Object esperado, Object obtenido) {
        if (!Objects.equals(esperado, obtenido)) {
            throw new AssertionError("se esperaba <" + esperado + "> pero fue <" + obtenido + ">");
        }
    }

    /**
     * @param esperado valor esperado
     * @param obtenido valor obtenido
     */
    public static void iguales(double esperado, double obtenido) {
        if (Math.abs(esperado - obtenido) > 1e-9) {
            throw new AssertionError("se esperaba <" + esperado + "> pero fue <" + obtenido + ">");
        }
    }

    /**
     * Comprueba que un bloque lance una excepción del tipo indicado.
     *
     * @param tipo   tipo de excepción esperado
     * @param bloque código que debe fallar
     * @param <T>    tipo de excepción
     * @return la excepción lanzada, para revisar sus detalles
     */
    public static <T extends Throwable> T lanza(Class<T> tipo, Caso bloque) {
        try {
            bloque.ejecutar();
        } catch (Throwable error) {
            if (tipo.isInstance(error)) {
                return tipo.cast(error);
            }
            throw new AssertionError("se esperaba " + tipo.getSimpleName() + " pero se lanzó " + error, error);
        }
        throw new AssertionError("se esperaba " + tipo.getSimpleName() + " y no se lanzó nada");
    }

    /** @return número de casos aprobados */
    public static int aprobados() {
        return aprobados;
    }

    /** @return número de casos fallidos */
    public static int fallidos() {
        return fallidos;
    }
}
