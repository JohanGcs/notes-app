package prueba;

import static prueba.Verificar.caso;
import static prueba.Verificar.iguales;
import static prueba.Verificar.lanza;
import static prueba.Verificar.verdadero;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import controlador.ControladorNotas;
import controlador.DatosFormulario;
import modelo.Estudiante;
import modelo.ValidacionException;
import persistencia.ExportadorCsv;
import persistencia.RepositorioEstudiantes;
import persistencia.ResultadoCarga;
import servicio.CalculadoraNotas;
import servicio.RegistroEstudiantes;
import servicio.ValidadorEstudiante;

/**
 * Pruebas del controlador usando un repositorio en memoria, lo que demuestra
 * el beneficio de depender de la interfaz {@link RepositorioEstudiantes}.
 *
 * @author Johan Camilo Garavito
 */
final class PruebaControladorNotas {

    private PruebaControladorNotas() {
    }

    /** Repositorio falso que guarda en una lista y puede simular fallos. */
    private static final class RepositorioMemoria implements RepositorioEstudiantes {
        private List<Estudiante> guardados = new ArrayList<>();
        private boolean fallar;

        @Override
        public ResultadoCarga cargar() throws IOException {
            if (fallar) {
                throw new IOException("disco no disponible");
            }
            return new ResultadoCarga(guardados, List.of());
        }

        @Override
        public void guardar(List<Estudiante> estudiantes) throws IOException {
            if (fallar) {
                throw new IOException("disco lleno");
            }
            guardados = new ArrayList<>(estudiantes);
        }

        @Override
        public Path getUbicacion() {
            return Paths.get("memoria");
        }
    }

    private static ControladorNotas crear(RepositorioMemoria repo) {
        CalculadoraNotas calc = new CalculadoraNotas();
        return new ControladorNotas(new RegistroEstudiantes(), new ValidadorEstudiante(), calc, repo,
                new ExportadorCsv(calc));
    }

    private static DatosFormulario datos(String codigo, String p1) {
        return new DatosFormulario(codigo, "Ana", "Ruiz", p1, "3", "3");
    }

    static void ejecutar() {
        caso("registrar marca cambios y notifica a los oyentes", () -> {
            ControladorNotas c = crear(new RepositorioMemoria());
            AtomicInteger avisos = new AtomicInteger();
            c.agregarOyente(avisos::incrementAndGet);
            c.registrar(datos("A1", "4"));
            verdadero(c.hayCambiosSinGuardar(), "debería haber cambios");
            iguales(1, avisos.get());
        });

        caso("guardar limpia la marca de cambios", () -> {
            RepositorioMemoria repo = new RepositorioMemoria();
            ControladorNotas c = crear(repo);
            c.registrar(datos("A1", "4"));
            c.guardar();
            verdadero(!c.hayCambiosSinGuardar(), "no debería haber cambios");
            iguales(1, repo.guardados.size());
        });

        caso("un fallo al guardar conserva la marca de cambios", () -> {
            RepositorioMemoria repo = new RepositorioMemoria();
            ControladorNotas c = crear(repo);
            c.registrar(datos("A1", "4"));
            repo.fallar = true;
            lanza(IOException.class, c::guardar);
            verdadero(c.hayCambiosSinGuardar(), "los cambios siguen pendientes");
        });

        caso("un fallo al cargar no borra los datos en memoria", () -> {
            RepositorioMemoria repo = new RepositorioMemoria();
            ControladorNotas c = crear(repo);
            c.registrar(datos("A1", "4"));
            repo.fallar = true;
            lanza(IOException.class, c::cargar);
            iguales(1, c.listar().size());
        });

        caso("datos inválidos no modifican el registro", () -> {
            ControladorNotas c = crear(new RepositorioMemoria());
            lanza(ValidacionException.class, () -> c.registrar(datos("A1", "8")));
            verdadero(c.listar().isEmpty() && !c.hayCambiosSinGuardar(), "no debería cambiar nada");
        });

        caso("vista previa de la definitiva", () -> {
            ControladorNotas c = crear(new RepositorioMemoria());
            iguales(3.8, c.previsualizarDefinitiva(new DatosFormulario("", "", "", "4", "3", "4.5")).getAsDouble());
            verdadero(c.previsualizarDefinitiva(datos("", "")).isEmpty(), "incompleto debe ser vacío");
        });
    }
}
