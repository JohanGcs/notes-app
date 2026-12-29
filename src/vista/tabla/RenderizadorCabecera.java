package vista.tabla;

import java.awt.Component;
import java.awt.Font;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import vista.componentes.Tema;

/**
 * Renderizador de la cabecera de la tabla: fondo gris claro, texto en
 * mayúsculas pequeñas y una flecha que indica la columna y el sentido del
 * ordenamiento.
 *
 * @author Johan Camilo Garavito
 */
final class RenderizadorCabecera extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    /** Configuración regional para pasar a mayúsculas respetando tildes. */
    private static final Locale ESPANOL = Locale.forLanguageTag("es");

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
        String texto = valor == null ? "" : valor.toString().toUpperCase(ESPANOL);
        celda.setText(texto + flechaOrden(tabla, columna));
        celda.setFont(Tema.fuente(Font.BOLD, 11));
        celda.setForeground(Tema.TEXTO_SECUNDARIO);
        celda.setBackground(Tema.FILA_ALTERNA);
        celda.setOpaque(true);
        int modelo = tabla.convertColumnIndexToModel(columna);
        boolean centrada = modelo >= ModeloTablaEstudiantes.COL_PARCIAL_1
                && modelo <= ModeloTablaEstudiantes.COL_DEFINITIVA;
        celda.setHorizontalAlignment(centrada ? SwingConstants.CENTER : SwingConstants.LEFT);
        celda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(0, 16, 0, 16)));
        return celda;
    }

    private static String flechaOrden(JTable tabla, int columna) {
        RowSorter<?> ordenador = tabla.getRowSorter();
        if (ordenador == null || ordenador.getSortKeys().isEmpty()) {
            return "";
        }
        RowSorter.SortKey clave = ordenador.getSortKeys().get(0);
        if (clave.getColumn() != tabla.convertColumnIndexToModel(columna)) {
            return "";
        }
        return clave.getSortOrder() == SortOrder.ASCENDING ? "  ▲"
                : clave.getSortOrder() == SortOrder.DESCENDING ? "  ▼" : "";
    }
}
