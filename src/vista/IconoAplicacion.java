package vista;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import vista.componentes.Icono;
import vista.componentes.Tema;

/**
 * Genera en memoria el icono de la ventana (birrete blanco sobre un cuadrado
 * redondeado con el degradado de la marca), sin depender de archivos externos.
 *
 * @author Johan Camilo Garavito
 */
final class IconoAplicacion {

    private IconoAplicacion() {
    }

    /**
     * @param tamano lado de la imagen en píxeles
     * @return la imagen del icono
     */
    static BufferedImage crear(int tamano) {
        BufferedImage imagen = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = Tema.suavizar(imagen.createGraphics());
        g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIO, tamano, tamano, Tema.ACENTO));
        int radio = tamano / 4;
        g2.fillRoundRect(0, 0, tamano, tamano, radio, radio);
        int lado = Math.round(tamano * 0.66f);
        int margen = (tamano - lado) / 2;
        new Icono(Icono.Tipo.BIRRETE, lado, Color.WHITE).paintIcon(null, g2, margen, margen);
        g2.dispose();
        return imagen;
    }
}
