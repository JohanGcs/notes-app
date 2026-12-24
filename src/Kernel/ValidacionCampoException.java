package Kernel;

// Programa: Excepcion de validacion de campos
// Autor: Johan Camilo
// Fecha: 24/05/2026
public class ValidacionCampoException extends RuntimeException {
    public ValidacionCampoException(String mensaje) {
        super(mensaje);
    }
}

