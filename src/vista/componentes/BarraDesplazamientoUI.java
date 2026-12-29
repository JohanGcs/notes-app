package vista.componentes;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Barra de desplazamiento delgada y redondeada, sin flechas, al estilo de las
 * aplicaciones modernas.
 *
 * @author Johan Camilo Garavito
 */
public class BarraDesplazamientoUI extends BasicScrollBarUI {

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle zona) {
        g.setColor(Tema.SUPERFICIE);
        g.fillRect(zona.x, zona.y, zona.width, zona.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle zona) {
        if (zona.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(isDragging || isThumbRollover() ? Tema.TEXTO_TENUE : Tema.BORDE_CONTROL);
        int margen = 2;
        int ancho = zona.width - margen * 2;
        int alto = zona.height - margen * 2;
        int radio = Math.min(ancho, alto);
        g2.fillRoundRect(zona.x + margen, zona.y + margen, ancho, alto, radio, radio);
        g2.dispose();
    }

    @Override
    protected JButton createDecreaseButton(int orientacion) {
        return botonInvisible();
    }

    @Override
    protected JButton createIncreaseButton(int orientacion) {
        return botonInvisible();
    }

    private static JButton botonInvisible() {
        JButton boton = new JButton();
        Dimension cero = new Dimension(0, 0);
        boton.setPreferredSize(cero);
        boton.setMinimumSize(cero);
        boton.setMaximumSize(cero);
        return boton;
    }
}
