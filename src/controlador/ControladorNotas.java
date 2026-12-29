package controlador;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

import modelo.Campo;
import modelo.EstadoAcademico;
import modelo.Estudiante;
import modelo.ResumenCurso;
import modelo.ValidacionException;
import persistencia.ExportadorCsv;
import persistencia.RepositorioEstudiantes;
import persistencia.ResultadoCarga;
import servicio.CalculadoraNotas;
import servicio.RegistroEstudiantes;
import servicio.ValidadorEstudiante;

/**
 * Controlador de la aplicación (la "C" de MVC).
 *
 * <p>Es el único punto por el que la vista modifica los datos. Coordina la
 * validación, el registro en memoria, el cálculo de notas y la persistencia, y
 * lleva la cuenta de si hay cambios sin guardar. Cada vez que el estado cambia
 * avisa a los oyentes registrados para que la vista se actualice.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class ControladorNotas {

    private final RegistroEstudiantes registro;
    private final ValidadorEstudiante validador;
    private final CalculadoraNotas calculadora;
    private final RepositorioEstudiantes repositorio;
    private final ExportadorCsv exportador;

    /** Acciones a ejecutar cuando cambian los datos o el estado de guardado. */
    private final List<Runnable> oyentes = new ArrayList<>();

    /** Indica si el registro en memoria difiere de lo guardado en disco. */
    private boolean cambiosSinGuardar;

    /**
     * Crea el controlador con sus dependencias (inyección por constructor).
     *
     * @param registro    registro en memoria
     * @param validador   validador de datos
     * @param calculadora calculadora de notas
     * @param repositorio almacenamiento permanente
     * @param exportador  exportador a CSV
     */
    public ControladorNotas(RegistroEstudiantes registro, ValidadorEstudiante validador,
                            CalculadoraNotas calculadora, RepositorioEstudiantes repositorio,
                            ExportadorCsv exportador) {
        this.registro = Objects.requireNonNull(registro, "registro");
        this.validador = Objects.requireNonNull(validador, "validador");
        this.calculadora = Objects.requireNonNull(calculadora, "calculadora");
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.exportador = Objects.requireNonNull(exportador, "exportador");
    }

    /**
     * Registra a un oyente que se ejecuta después de cada cambio.
     *
     * @param oyente acción a ejecutar
     */
    public void agregarOyente(Runnable oyente) {
        oyentes.add(Objects.requireNonNull(oyente, "oyente"));
    }

    // ------------------------------------------------------------------
    // Operaciones sobre estudiantes
    // ------------------------------------------------------------------

    /**
     * Valida los datos y registra un estudiante nuevo.
     *
     * @param datos datos del formulario
     * @return el estudiante registrado, ya normalizado
     * @throws ValidacionException si los datos son inválidos o el código ya existe
     */
    public Estudiante registrar(DatosFormulario datos) {
        Estudiante estudiante = crear(datos);
        registro.agregar(estudiante);
        marcarCambio();
        return estudiante;
    }

    /**
     * Valida los datos y reemplaza a un estudiante existente.
     *
     * @param codigoOriginal código que tenía el estudiante antes de editarlo
     * @param datos          datos nuevos del formulario
     * @return el estudiante actualizado
     * @throws ValidacionException si los datos son inválidos, el estudiante ya no
     *                             existe o el código nuevo pertenece a otro
     */
    public Estudiante actualizar(String codigoOriginal, DatosFormulario datos) {
        Estudiante estudiante = crear(datos);
        registro.actualizar(codigoOriginal, estudiante);
        marcarCambio();
        return estudiante;
    }

    /**
     * Elimina un estudiante.
     *
     * @param codigo código del estudiante
     * @return {@code true} si existía y se eliminó
     */
    public boolean eliminar(String codigo) {
        boolean eliminado = registro.eliminar(codigo);
        if (eliminado) {
            marcarCambio();
        }
        return eliminado;
    }

    // ------------------------------------------------------------------
    // Persistencia
    // ------------------------------------------------------------------

    /**
     * Guarda el registro completo en el almacenamiento permanente.
     *
     * @throws IOException si no se puede escribir
     */
    public void guardar() throws IOException {
        repositorio.guardar(registro.listar());
        cambiosSinGuardar = false;
        notificar();
    }

    /**
     * Reemplaza el registro en memoria por el contenido del almacenamiento.
     * Si la lectura falla, el registro en memoria no se modifica.
     *
     * @return el resultado de la carga, con las advertencias de líneas descartadas
     * @throws IOException si el almacenamiento existe pero no se puede leer
     */
    public ResultadoCarga cargar() throws IOException {
        ResultadoCarga resultado = repositorio.cargar();
        registro.reemplazarTodos(resultado.estudiantes());
        cambiosSinGuardar = false;
        notificar();
        return resultado;
    }

    /**
     * Exporta el registro actual a CSV.
     *
     * @param destino archivo de destino
     * @throws IOException si no se puede escribir
     */
    public void exportarCsv(Path destino) throws IOException {
        exportador.exportar(registro.listar(), destino);
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /** @return copia inmodificable de los estudiantes en orden de registro */
    public List<Estudiante> listar() {
        return registro.listar();
    }

    /** @return las estadísticas actuales del curso */
    public ResumenCurso resumen() {
        return calculadora.resumir(registro.listar());
    }

    /**
     * @param estudiante el estudiante
     * @return su definitiva redondeada a dos decimales
     */
    public double definitiva(Estudiante estudiante) {
        return calculadora.calcularDefinitiva(estudiante);
    }

    /**
     * @param definitiva una definitiva
     * @return el estado académico que le corresponde
     */
    public EstadoAcademico estado(double definitiva) {
        return calculadora.determinarEstado(definitiva);
    }

    /**
     * Calcula la definitiva de un formulario a medio llenar, para la vista
     * previa. No lanza excepciones.
     *
     * @param datos datos del formulario
     * @return la definitiva si las tres notas son válidas; vacío en otro caso
     */
    public OptionalDouble previsualizarDefinitiva(DatosFormulario datos) {
        try {
            double p1 = validador.convertirNota(datos.parcial1(), Campo.PARCIAL_1);
            double p2 = validador.convertirNota(datos.parcial2(), Campo.PARCIAL_2);
            double ef = validador.convertirNota(datos.examenFinal(), Campo.EXAMEN_FINAL);
            return OptionalDouble.of(calculadora.calcularDefinitiva(p1, p2, ef));
        } catch (ValidacionException e) {
            return OptionalDouble.empty();
        }
    }

    /** @return {@code true} si hay cambios que aún no se guardaron */
    public boolean hayCambiosSinGuardar() {
        return cambiosSinGuardar;
    }

    /** @return la ubicación del archivo de datos */
    public Path getUbicacionDatos() {
        return repositorio.getUbicacion();
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private Estudiante crear(DatosFormulario datos) {
        Objects.requireNonNull(datos, "datos");
        return validador.crearEstudiante(datos.codigo(), datos.nombre(), datos.apellido(),
                datos.parcial1(), datos.parcial2(), datos.examenFinal());
    }

    private void marcarCambio() {
        cambiosSinGuardar = true;
        notificar();
    }

    private void notificar() {
        for (Runnable oyente : List.copyOf(oyentes)) {
            oyente.run();
        }
    }
}
