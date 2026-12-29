package prueba;

/**
 * Ejecuta toda la suite de pruebas y termina con código 1 si alguna falla, para
 * que pueda usarse en scripts o integración continua.
 *
 * <pre>java -cp "build/classes;build/test" prueba.EjecutarPruebas</pre>
 *
 * @author Johan Camilo Garavito
 */
public final class EjecutarPruebas {

    private EjecutarPruebas() {
    }

    /**
     * @param args no se usan
     * @throws Exception si una prueba no puede prepararse
     */
    public static void main(String[] args) throws Exception {
        System.out.println("CalculadoraNotas");
        PruebaCalculadoraNotas.ejecutar();
        System.out.println("ValidadorEstudiante");
        PruebaValidadorEstudiante.ejecutar();
        System.out.println("RegistroEstudiantes");
        PruebaRegistroEstudiantes.ejecutar();
        System.out.println("Persistencia");
        PruebaPersistencia.ejecutar();
        System.out.println("ControladorNotas");
        PruebaControladorNotas.ejecutar();

        System.out.println();
        System.out.println("Resultado: " + Verificar.aprobados() + " aprobadas, "
                + Verificar.fallidos() + " fallidas.");
        if (Verificar.fallidos() > 0) {
            System.exit(1);
        }
    }
}
