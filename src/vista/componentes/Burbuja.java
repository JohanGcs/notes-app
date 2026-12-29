package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/**
 * Círculo de color con un icono centrado. Se usa como distintivo visual de las
 * tarjetas de indicadores y del logotipo del encabezado.
 *
 * @author Johan Camilo Garavito
 */
public class Burbuja extends JComponent {

    private static final long serialVersionUID = 1L;

    private final Color fondo;
    private final transient Icono icono;
    private final int diametro;

    /**
     * Crea la burbuja.
     *
     * @param tipo       icono central
     * @param fondo      color del círculo
     * @param colorIcono color del icono
     * @param diametro   diámetro en píxeles
     */
    public Burbuja(Icono.Tipo tipo, Color fondo, Color colorIcono, int diametro) {
        this.fondo = fondo;
        this.diametro = diametro;
        this.icono = new Icono(tipo, Math.round(diametro * 0.48f), colorIcono);
        setOpaque(false);
        Dimension tamano = new Dimension(diametro, diametro);
        setPreferredSize(tamano);
        setMinimumSize(tamano);
        setMaximumSize(tamano);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(fondo);
        g2.fillOval(0, 0, diametro, diametro);
        int desplazamiento = (diametro - icono.getIconWidth()) / 2;
        icono.paintIcon(this, g2, desplazamiento, desplazamiento);
        g2.dispose();
    }
}
