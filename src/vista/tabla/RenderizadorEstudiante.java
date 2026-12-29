package vista.tabla;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import modelo.Estudiante;
import util.Formato;
import vista.componentes.Tema;

/**
 * Renderizador de la columna "Estudiante": dibuja un avatar circular con las
 * iniciales y, a su lado, el nombre completo. El color del avatar se deriva del
 * código, así cada estudiante conserva siempre el mismo color.
 *
 * @author Johan Camilo Garavito
 */
final class RenderizadorEstudiante extends JComponent implements TableCellRenderer {

    private static final long serialVersionUID = 1L;

    private static final int DIAMETRO = 30;
    private static final int MARGEN = 16;

    /** Paleta de colores de avatar. */
    private static final Color[] COLORES = {
        new Color(0x4F46E5), new Color(0x0EA5E9), new Color(0x10B981), new Color(0xF59E0B),
        new Color(0xEC4899), new Color(0x8B5CF6), new Color(0x14B8A6), new Color(0xEF4444)
    };

    private transient Estudiante estudiante;
    private Color fondo = Tema.SUPERFICIE;

    RenderizadorEstudiante() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        estudiante = valor instanceof Estudiante e ? e : null;
        fondo = TablaEstudiantes.fondoFila(fila, seleccionada);
        setToolTipText(estudiante == null ? null : estudiante.getNombreCompleto());
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(220, DIAMETRO + 8);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(fondo);
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (estudiante == null) {
            g2.dispose();
            return;
        }

        int y = (getHeight() - DIAMETRO) / 2;
        Color color = COLORES[Math.floorMod(estudiante.getClave().hashCode(), COLORES.length)];
        g2.setColor(Tema.mezclar(color, Color.WHITE, 0.82));
        g2.fillOval(MARGEN, y, DIAMETRO, DIAMETRO);

        String iniciales = Formato.iniciales(estudiante.getNombre(), estudiante.getApellido());
        g2.setFont(Tema.fuente(Font.BOLD, 11));
        FontMetrics m = g2.getFontMetrics();
        g2.setColor(Tema.mezclar(color, Color.BLACK, 0.15));
        g2.drawString(iniciales, MARGEN + (DIAMETRO - m.stringWidth(iniciales)) / 2,
                y + (DIAMETRO - m.getHeight()) / 2 + m.getAscent());

        g2.setFont(Tema.fuente(Font.BOLD, 13));
        m = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO);
        int xTexto = MARGEN + DIAMETRO + 12;
        String nombre = recortar(estudiante.getNombreCompleto(), m, getWidth() - xTexto - 8);
        g2.drawString(nombre, xTexto, (getHeight() - m.getHeight()) / 2 + m.getAscent());
        g2.dispose();
    }

    /** Recorta el texto con puntos suspensivos si no cabe en el ancho dado. */
    private static String recortar(String texto, FontMetrics m, int ancho) {
        if (m.stringWidth(texto) <= ancho) {
            return texto;
        }
        String puntos = "…";
        int fin = texto.length();
        while (fin > 0 && m.stringWidth(texto.substring(0, fin) + puntos) > ancho) {
            fin--;
        }
        return texto.substring(0, fin) + puntos;
    }
}
