package vista.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Panel blanco con esquinas redondeadas, borde sutil y sombra suave. Es la
 * superficie base sobre la que se agrupa cada bloque de la interfaz.
 *
 * @author Johan Camilo Garavito
 */
public class PanelTarjeta extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Espacio inferior reservado para la sombra. */
    private static final int SOMBRA = 3;

    /**
     * Crea una tarjeta.
     *
     * @param distribucion administrador de distribución del contenido
     * @param relleno      margen interno en píxeles
     */
    public PanelTarjeta(LayoutManager distribucion, int relleno) {
        super(distribucion);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(relleno, relleno, relleno + SOMBRA, relleno));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int radio = Tema.RADIO_TARJETA;
        int ancho = getWidth();
        int alto = getHeight() - SOMBRA;

        g2.setColor(new Color(16, 24, 40, 8));
        g2.fillRoundRect(0, 3, ancho, alto, radio, radio);
        g2.setColor(new Color(16, 24, 40, 12));
        g2.fillRoundRect(0, 1, ancho, alto, radio, radio);

        g2.setColor(Tema.SUPERFICIE);
        g2.fillRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
        g2.setColor(Tema.BORDE);
        g2.drawRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
        g2.dispose();
    }
}
