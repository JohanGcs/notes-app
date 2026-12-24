package Kernel;

// Programa: Validaciones de NotasApp
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class ValidadorApp {
    public void validarNombreApellido(String texto, String campo) {
        String textoLimpio = texto.trim();
        if (textoLimpio.length() == 0) {
            throw new ValidacionCampoException("Dato invalido en " + campo + ". No puede dejar el campo vacio.");
        }

        for (int i = 0; i < textoLimpio.length(); i++) {
            char caracter = textoLimpio.charAt(i);
            boolean esMayuscula = caracter >= 'A' && caracter <= 'Z';
            boolean esMinuscula = caracter >= 'a' && caracter <= 'z';
            boolean esEspacio = caracter == ' ';

            if (!esMayuscula && !esMinuscula && !esEspacio) {
                throw new ValidacionCampoException("Dato invalido en " + campo + ". Solo se permiten letras.");
            }
        }
    }

    public void validarCodigo(String codigo) {
        String textoLimpio = codigo.trim();
        if (textoLimpio.length() == 0) {
            throw new ValidacionCampoException("Dato invalido en codigo. No puede dejar el campo vacio.");
        }
    }

    public double convertirDouble(String texto, String campo) {
        String textoLimpio = texto.trim();
        if (textoLimpio.length() == 0) {
            throw new ValidacionCampoException("Dato invalido en " + campo + ". Debe ingresar un numero.");
        }

        try {
            return Double.parseDouble(textoLimpio);
        } catch (NumberFormatException ex) {
            throw new ValidacionCampoException("Dato invalido en " + campo + ". Debe ingresar un numero.");
        }
    }

    public void validarNota(double nota, String campo) {
        if (nota < 0.0 || nota > 5.0) {
            throw new ValidacionCampoException("Dato invalido en " + campo + ". Debe estar entre 0 y 5.");
        }
    }
}
