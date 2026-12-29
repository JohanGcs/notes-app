package controlador;

/**
 * Datos tal como el usuario los escribe en el formulario, todavía sin validar.
 *
 * <p>Separa la vista de la validación: la vista solo recoge textos y el
 * controlador decide si son válidos.</p>
 *
 * @param codigo      código institucional
 * @param nombre      nombre o nombres
 * @param apellido    apellido o apellidos
 * @param parcial1    nota del primer parcial
 * @param parcial2    nota del segundo parcial
 * @param examenFinal nota del examen final
 * @author Johan Camilo Garavito
 */
public record DatosFormulario(String codigo, String nombre, String apellido,
                              String parcial1, String parcial2, String examenFinal) {
}
