package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/**
 * Etiqueta en forma de píldora con fondo de color, usada para mostrar estados
 * como "Aprobado" o "Reprobado".
 *
 * @author Johan Camilo Garavito
 */
public class Chip extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final int RELLENO_HORIZONTAL = 10;
    private static final int ALTO = 24;
    private static final int DIAMETRO_PUNTO = 6;

    private String texto = "";
    private Color fondo = Tema.BORDE;
    private Color colorTexto = Tema.TEXTO_SECUNDARIO;

    /** Crea un chip vacío. */
    public Chip() {
        setFont(Tema.fuente(Font.BOLD, 12));
        setOpaque(false);
    }

    /**
     * Cambia el contenido del chip.
     *
     * @param nuevoTexto texto
     * @param nuevoFondo color de fondo
     * @param nuevoColor color del texto y del punto
     */
    public void configurar(String nuevoTexto, Color nuevoFondo, Color nuevoColor) {
        this.texto = nuevoTexto == null ? "" : nuevoTexto;
        this.fondo = nuevoFondo;
        this.colorTexto = nuevoColor;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metricas = getFontMetrics(getFont());
        int ancho = RELLENO_HORIZONTAL * 2 + DIAMETRO_PUNTO + 6 + metricas.stringWidth(texto);
        return new Dimension(ancho, ALTO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        Dimension tamano = getPreferredSize();
        int y = (getHeight() - ALTO) / 2;
        g2.setColor(fondo);
        g2.fillRoundRect(0, y, tamano.width, ALTO, ALTO, ALTO);

        g2.setColor(colorTexto);
        g2.fillOval(RELLENO_HORIZONTAL, y + (ALTO - DIAMETRO_PUNTO) / 2, DIAMETRO_PUNTO, DIAMETRO_PUNTO);

        g2.setFont(getFont());
        FontMetrics metricas = g2.getFontMetrics();
        int base = y + (ALTO - metricas.getHeight()) / 2 + metricas.getAscent();
        g2.drawString(texto, RELLENO_HORIZONTAL + DIAMETRO_PUNTO + 6, base);
        g2.dispose();
    }
}
