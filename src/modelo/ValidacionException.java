package modelo;

import java.util.Objects;

/**
 * Error de negocio provocado por un dato inválido o por una operación que viola
 * una regla del registro (por ejemplo, un código duplicado).
 *
 * <p>Es una excepción no comprobada porque representa errores esperables del
 * usuario que la interfaz atrapa y muestra; no son fallos del programa.</p>
 *
 * @author Johan Camilo Garavito
 */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Campo que originó el error. */
    private final Campo campo;

    /**
     * Crea la excepción asociada a un campo.
     *
     * @param campo   campo que originó el error
     * @param mensaje descripción legible del problema
     */
    public ValidacionException(Campo campo, String mensaje) {
        super(mensaje);
        this.campo = Objects.requireNonNull(campo, "campo");
    }

    /** @return el campo que originó el error, nunca {@code null} */
    public Campo getCampo() {
        return campo;
    }
}
