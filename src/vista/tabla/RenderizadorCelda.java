package vista.tabla;

import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import servicio.CalculadoraNotas;
import util.Formato;
import vista.componentes.Tema;

/**
 * Renderizador de celdas de texto y notas: relleno cómodo, filas alternas y
 * notas con dos decimales. En modo "definitiva" la nota se muestra en negrita y
 * en verde o rojo según apruebe o no.
 *
 * @author Johan Camilo Garavito
 */
final class RenderizadorCelda extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final boolean resaltarDefinitiva;

    /**
     * @param resaltarDefinitiva {@code true} para la columna de la definitiva
     */
    RenderizadorCelda(boolean resaltarDefinitiva) {
        this.resaltarDefinitiva = resaltarDefinitiva;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
        celda.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        celda.setBackground(TablaEstudiantes.fondoFila(fila, seleccionada));
        celda.setFont(Tema.fuente(Font.PLAIN, 13));
        celda.setForeground(Tema.TEXTO);

        if (valor instanceof Double nota) {
            celda.setText(Formato.nota(nota));
            celda.setHorizontalAlignment(SwingConstants.CENTER);
            if (resaltarDefinitiva) {
                celda.setFont(Tema.fuente(Font.BOLD, 14));
                celda.setForeground(nota >= CalculadoraNotas.NOTA_APROBATORIA
                        ? Tema.EXITO_OSCURO : Tema.PELIGRO_OSCURO);
            }
        } else {
            celda.setHorizontalAlignment(SwingConstants.LEFT);
            celda.setForeground(Tema.TEXTO_SECUNDARIO);
            celda.setFont(Tema.fuente(Font.BOLD, 12));
        }
        return celda;
    }
}
