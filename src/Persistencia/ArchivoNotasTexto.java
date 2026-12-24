package Persistencia;

import Kernel.Estudiante;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Programa: Persistencia en archivo de texto
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class ArchivoNotasTexto {
    private static final String SEPARADOR = ";";

    public void guardar(List<Estudiante> estudiantes, File archivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            for (Estudiante estudiante : estudiantes) {
                writer.write(formatearLinea(estudiante));
                writer.newLine();
            }
        }
    }

    public List<Estudiante> cargar(File archivo) throws IOException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String texto = linea.trim();
                if (texto.length() == 0) {
                    continue;
                }
                Estudiante estudiante = parsearLinea(texto);
                if (estudiante != null) {
                    estudiantes.add(estudiante);
                }
            }
        }

        return estudiantes;
    }

    private String formatearLinea(Estudiante estudiante) {
        return estudiante.getCodigo() + SEPARADOR
                + estudiante.getNombre() + SEPARADOR
                + estudiante.getApellido() + SEPARADOR
                + estudiante.getParcial1() + SEPARADOR
                + estudiante.getParcial2() + SEPARADOR
                + estudiante.getExamenFinal();
    }

    private Estudiante parsearLinea(String linea) {
        String[] partes = linea.split(SEPARADOR);
        if (partes.length < 6) {
            return null;
        }

        Estudiante estudiante = new Estudiante();
        estudiante.setCodigo(partes[0].trim());
        estudiante.setNombre(partes[1].trim());
        estudiante.setApellido(partes[2].trim());
        estudiante.setParcial1(parsearDoubleSeguro(partes[3]));
        estudiante.setParcial2(parsearDoubleSeguro(partes[4]));
        estudiante.setExamenFinal(parsearDoubleSeguro(partes[5]));

        return estudiante;
    }

    private double parsearDoubleSeguro(String texto) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }
}

