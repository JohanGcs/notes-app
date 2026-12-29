package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/**
 * Icono vectorial dibujado con Java2D.
 *
 * <p>Los iconos se definen sobre una cuadrícula de 24 × 24 unidades y se escalan
 * al tamaño pedido, por lo que se ven nítidos en cualquier resolución y no
 * dependen de archivos de imagen externos. Si no se indica color, usan el color
 * de texto del componente que los contiene.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class Icono implements Icon {

    /** Catálogo de iconos disponibles. */
    public enum Tipo {
        /** Signo más. */
        AGREGAR,
        /** Disquete. */
        GUARDAR,
        /** Flecha circular. */
        RECARGAR,
        /** Flecha hacia arriba saliendo de una bandeja. */
        EXPORTAR,
        /** Papelera. */
        ELIMINAR,
        /** Equis. */
        CERRAR,
        /** Lupa. */
        BUSCAR,
        /** Dos personas. */
        ESTUDIANTES,
        /** Gráfico de barras. */
        PROMEDIO,
        /** Marca de verificación. */
        APROBADO,
        /** Equis dentro de un círculo. */
        REPROBADO,
        /** Lápiz. */
        EDITAR,
        /** Birrete de graduación. */
        BIRRETE,
        /** Signo de exclamación dentro de un círculo. */
        ALERTA
    }

    private final Tipo tipo;
    private final int tamano;
    private final Color color;

    /**
     * Crea un icono.
     *
     * @param tipo   forma del icono
     * @param tamano lado en píxeles
     * @param color  color del trazo, o {@code null} para heredar el del componente
     */
    public Icono(Tipo tipo, int tamano, Color color) {
        this.tipo = tipo;
        this.tamano = tamano;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.translate(x, y);
        g2.scale(tamano / 24.0, tamano / 24.0);
        Color trazo = color != null ? color
                : componente != null ? componente.getForeground() : Tema.TEXTO;
        g2.setColor(trazo);
        g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    /**
     * Dibuja la forma del icono sobre la cuadrícula de 24 × 24.
     *
     * @param g2 contexto ya escalado
     */
    private void dibujar(Graphics2D g2) {
        switch (tipo) {
            case AGREGAR -> {
                linea(g2, 12, 5, 12, 19);
                linea(g2, 5, 12, 19, 12);
            }
            case GUARDAR -> {
                g2.draw(new RoundRectangle2D.Double(4, 4, 16, 16, 4, 4));
                g2.draw(trazo(8, 4, 8, 9, 15, 9, 15, 4));
                linea(g2, 8, 15.5, 16, 15.5);
            }
            case RECARGAR -> {
                g2.draw(new Arc2D.Double(5, 5, 14, 14, 60, 290, Arc2D.OPEN));
                g2.draw(trazo(19.5, 4.5, 19.5, 9.5, 14.5, 9.5));
            }
            case EXPORTAR -> {
                linea(g2, 12, 4, 12, 15);
                g2.draw(trazo(7.5, 8.5, 12, 4, 16.5, 8.5));
                g2.draw(trazo(4, 14, 4, 20, 20, 20, 20, 14));
            }
            case ELIMINAR -> {
                linea(g2, 4, 7, 20, 7);
                g2.draw(trazo(9, 7, 9, 4, 15, 4, 15, 7));
                g2.draw(trazo(6.5, 7, 7.5, 20, 16.5, 20, 17.5, 7));
                linea(g2, 10, 11, 10, 16);
                linea(g2, 14, 11, 14, 16);
            }
            case CERRAR -> {
                linea(g2, 6.5, 6.5, 17.5, 17.5);
                linea(g2, 17.5, 6.5, 6.5, 17.5);
            }
            case BUSCAR -> {
                g2.draw(new Ellipse2D.Double(4, 4, 12.5, 12.5));
                linea(g2, 15, 15, 20, 20);
            }
            case ESTUDIANTES -> {
                g2.draw(new Ellipse2D.Double(5, 4, 8, 8));
                g2.draw(new Arc2D.Double(2.5, 14, 13, 12, 0, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(14.5, 5, 6, 6, 270, 270, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(15.5, 14, 6.5, 12, 0, 90, Arc2D.OPEN));
            }
            case PROMEDIO -> {
                linea(g2, 5, 20, 5, 14);
                linea(g2, 10, 20, 10, 9);
                linea(g2, 15, 20, 15, 12);
                linea(g2, 20, 20, 20, 5);
            }
            case APROBADO -> g2.draw(trazo(5, 12.5, 10, 17.5, 19, 7));
            case REPROBADO -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                linea(g2, 9, 9, 15, 15);
                linea(g2, 15, 9, 9, 15);
            }
            case EDITAR -> {
                Path2D lapiz = trazo(4, 20, 4.5, 16, 15.5, 5, 19, 8.5, 8, 19.5);
                lapiz.closePath();
                g2.draw(lapiz);
                linea(g2, 13, 7.5, 16.5, 11);
            }
            case BIRRETE -> {
                Path2D tablero = trazo(1.5, 9, 12, 4, 22.5, 9, 12, 14);
                tablero.closePath();
                g2.draw(tablero);
                Path2D copa = new Path2D.Double();
                copa.moveTo(6, 11.5);
                copa.lineTo(6, 16);
                copa.quadTo(12, 20.5, 18, 16);
                copa.lineTo(18, 11.5);
                g2.draw(copa);
                linea(g2, 22.5, 9, 22.5, 15);
            }
            case ALERTA -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                linea(g2, 12, 8, 12, 12.5);
                linea(g2, 12, 16, 12, 16.2);
            }
            default -> throw new IllegalStateException("Icono sin dibujo: " + tipo);
        }
    }

    private static void linea(Graphics2D g2, double x1, double y1, double x2, double y2) {
        g2.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    /**
     * Crea una polilínea abierta a partir de pares de coordenadas.
     *
     * @param puntos coordenadas {@code x1, y1, x2, y2, ...}
     * @return el trazo
     */
    private static Path2D trazo(double... puntos) {
        Path2D camino = new Path2D.Double();
        camino.moveTo(puntos[0], puntos[1]);
        for (int i = 2; i < puntos.length; i += 2) {
            camino.lineTo(puntos[i], puntos[i + 1]);
        }
        return camino;
    }
}
