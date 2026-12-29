package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Encabezado de la ventana: franja con degradado índigo-violeta, logotipo,
 * título, subtítulo y una zona a la derecha para botones de acción.
 *
 * @author Johan Camilo Garavito
 */
public class Encabezado extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JLabel subtitulo;

    /**
     * Crea el encabezado.
     *
     * @param titulo         nombre de la aplicación
     * @param textoSubtitulo descripción breve bajo el título
     */
    public Encabezado(String titulo, String textoSubtitulo) {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel marca = new JPanel(new BorderLayout(14, 0));
        marca.setOpaque(false);
        marca.add(new Burbuja(Icono.Tipo.BIRRETE, Tema.conAlfa(Color.WHITE, 45), Color.WHITE, 48),
                BorderLayout.WEST);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(Tema.fuente(Font.BOLD, 22));
        etiquetaTitulo.setForeground(Color.WHITE);
        subtitulo = new JLabel(textoSubtitulo);
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 13));
        subtitulo.setForeground(Tema.conAlfa(Color.WHITE, 215));
        textos.add(etiquetaTitulo);
        textos.add(subtitulo);
        marca.add(textos, BorderLayout.CENTER);

        acciones.setOpaque(false);
        JPanel contenedorAcciones = new JPanel(new GridLayout(1, 1));
        contenedorAcciones.setOpaque(false);
        contenedorAcciones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        contenedorAcciones.add(acciones);

        add(marca, BorderLayout.WEST);
        add(contenedorAcciones, BorderLayout.EAST);
    }

    /**
     * Agrega un componente (normalmente un botón) a la zona de acciones.
     *
     * @param accion componente a agregar
     */
    public void agregarAccion(JComponent accion) {
        acciones.add(accion);
    }

    /**
     * Cambia el subtítulo.
     *
     * @param texto nuevo subtítulo
     */
    public void setSubtitulo(String texto) {
        subtitulo.setText(texto);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int ancho = getWidth();
        int alto = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIO, ancho, alto, Tema.ACENTO));
        g2.fillRect(0, 0, ancho, alto);

        // Círculos decorativos translúcidos.
        g2.setColor(Tema.conAlfa(Color.WHITE, 18));
        g2.fillOval(ancho - 260, -120, 260, 260);
        g2.fillOval(ancho - 420, alto - 40, 180, 180);
        g2.setColor(Tema.conAlfa(Color.WHITE, 10));
        g2.fillOval(ancho / 2 - 60, -90, 200, 200);
        g2.dispose();
    }
}
