package prueba;

import static prueba.Verificar.caso;
import static prueba.Verificar.iguales;
import static prueba.Verificar.verdadero;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import modelo.Estudiante;
import persistencia.ExportadorCsv;
import persistencia.RepositorioArchivoTexto;
import persistencia.ResultadoCarga;
import servicio.CalculadoraNotas;
import servicio.ValidadorEstudiante;

/**
 * Pruebas del repositorio de archivo de texto y del exportador CSV. Cada caso
 * trabaja en una carpeta temporal que se borra al final.
 *
 * @author Johan Camilo Garavito
 */
final class PruebaPersistencia {

    private PruebaPersistencia() {
    }

    static void ejecutar() throws IOException {
        Path carpeta = Files.createTempDirectory("notasapp-prueba");
        try {
            casos(carpeta);
        } finally {
            borrar(carpeta);
        }
    }

    private static void casos(Path carpeta) {
        ValidadorEstudiante validador = new ValidadorEstudiante();

        caso("archivo inexistente devuelve resultado vacío", () -> {
            ResultadoCarga r = new RepositorioArchivoTexto(carpeta.resolve("no-existe.txt"), validador).cargar();
            verdadero(r.estudiantes().isEmpty() && !r.tieneAdvertencias(), "debería estar vacío");
        });

        caso("guardar y cargar conserva los datos (tildes incluidas)", () -> {
            Path archivo = carpeta.resolve("sub/carpeta/datos.txt");
            RepositorioArchivoTexto repo = new RepositorioArchivoTexto(archivo, validador);
            List<Estudiante> originales = List.of(
                    new Estudiante("A1", "José", "Muñoz", 4.5, 3.25, 2.0),
                    new Estudiante("B2", "Ana María", "O'Neil", 0.0, 5.0, 3.3333));
            repo.guardar(originales);
            iguales(originales, repo.cargar().estudiantes());
            verdadero(Files.readString(archivo, StandardCharsets.UTF_8).contains("Muñoz"), "debería ser UTF-8");
        });

        caso("no deja archivos temporales tras guardar", () -> {
            Path archivo = carpeta.resolve("limpio/datos.txt");
            new RepositorioArchivoTexto(archivo, validador).guardar(List.of());
            try (Stream<Path> contenido = Files.list(archivo.getParent())) {
                iguales(1L, contenido.count());
            }
        });

        caso("lee el formato de la versión anterior y omite líneas dañadas", () -> {
            Path archivo = carpeta.resolve("antiguo.txt");
            Files.writeString(archivo, String.join("\n",
                    "sdads;Johan Camilo Garavito;sdasdas;3.0;2.0;5.0",
                    "",
                    "202510200091;Juan pablo;Hernandez;1.0;1.0;2.0",
                    "malo;Sin;Notas",
                    "X9;Ana;Ruiz;7.0;1;1",
                    "SDADS;Copia;Repetida;1;1;1"), StandardCharsets.UTF_8);
            ResultadoCarga r = new RepositorioArchivoTexto(archivo, validador).cargar();
            iguales(2, r.estudiantes().size());
            iguales(3, r.advertencias().size());
            verdadero(r.advertencias().get(0).startsWith("Línea 4"), "la advertencia debe indicar la línea");
        });

        caso("ignora la marca BOM que agregan algunos editores", () -> {
            Path archivo = carpeta.resolve("bom.txt");
            Files.writeString(archivo, "\uFEFFA1;Ana;Ruiz;3;3;3\n", StandardCharsets.UTF_8);
            ResultadoCarga r = new RepositorioArchivoTexto(archivo, validador).cargar();
            iguales(1, r.estudiantes().size());
            verdadero(!r.tieneAdvertencias(), "no debería haber advertencias");
        });

        caso("lee archivos en ISO-8859-1", () -> {
            Path archivo = carpeta.resolve("latin1.txt");
            Files.write(archivo, "Z1;Ñandú;Pérez;3;3;3\n".getBytes(StandardCharsets.ISO_8859_1));
            ResultadoCarga r = new RepositorioArchivoTexto(archivo, validador).cargar();
            iguales("Ñandú", r.estudiantes().get(0).getNombre());
        });

        caso("exporta CSV con BOM, encabezado, definitiva y estado", () -> {
            Path csv = carpeta.resolve("notas.csv");
            new ExportadorCsv(new CalculadoraNotas()).exportar(
                    List.of(new Estudiante("A1", "Ana", "Ruiz", 4.0, 3.0, 4.5)), csv);
            List<String> lineas = Files.readAllLines(csv, StandardCharsets.UTF_8);
            verdadero(lineas.get(0).startsWith("\uFEFFCódigo;"), "debería iniciar con BOM y encabezado");
            iguales("A1;Ana;Ruiz;4.00;3.00;4.50;3.80;Aprobado", lineas.get(1));
        });
    }

    private static void borrar(Path carpeta) throws IOException {
        try (Stream<Path> rutas = Files.walk(carpeta)) {
            for (Path ruta : rutas.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(ruta);
            }
        }
    }
}
