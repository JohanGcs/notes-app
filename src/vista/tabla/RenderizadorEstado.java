package vista.tabla;

import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import modelo.EstadoAcademico;
import vista.componentes.Chip;
import vista.componentes.Tema;

/**
 * Renderizador de la columna "Estado": muestra un chip verde o rojo.
 *
 * @author Johan Camilo Garavito
 */
final class RenderizadorEstado extends JPanel implements TableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final Chip chip = new Chip();

    RenderizadorEstado() {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 0, 8));
        add(chip);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        setBackground(TablaEstudiantes.fondoFila(fila, seleccionada));
        if (valor instanceof EstadoAcademico estado) {
            chip.configurar(estado.getEtiqueta(), Tema.fondoEstado(estado), Tema.textoEstado(estado));
        } else {
            chip.configurar("", getBackground(), getBackground());
        }
        return this;
    }
}
