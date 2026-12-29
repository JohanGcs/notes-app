package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

/**
 * Campo de texto con esquinas redondeadas, texto de ayuda (placeholder),
 * icono opcional a la izquierda y tres estados de borde: normal, con foco
 * (índigo con halo) y con error (rojo).
 *
 * @author Johan Camilo Garavito
 */
public class CampoTexto extends JTextField {

    private static final long serialVersionUID = 1L;

    private static final int RELLENO_HORIZONTAL = 12;
    private static final int ANCHO_ICONO = 16;

    private final String ayuda;
    private final transient Icono icono;
    private boolean error;

    /**
     * Crea un campo sin icono.
     *
     * @param ayuda texto gris que se muestra mientras el campo está vacío
     */
    public CampoTexto(String ayuda) {
        this(ayuda, null);
    }

    /**
     * Crea un campo con icono.
     *
     * @param ayuda texto gris que se muestra mientras el campo está vacío
     * @param tipo  icono a la izquierda, o {@code null}
     */
    public CampoTexto(String ayuda, Icono.Tipo tipo) {
        this.ayuda = ayuda;
        this.icono = tipo == null ? null : new Icono(tipo, ANCHO_ICONO, Tema.TEXTO_TENUE);
        int izquierda = RELLENO_HORIZONTAL + (icono == null ? 0 : ANCHO_ICONO + 8);
        setBorder(BorderFactory.createEmptyBorder(0, izquierda, 0, RELLENO_HORIZONTAL));
        setOpaque(false);
        setFont(Tema.fuente(Font.PLAIN, 13));
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.PRIMARIO);
        setSelectionColor(new Color(0xC7D2FE));
        setSelectedTextColor(Tema.TEXTO);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    /**
     * Activa o desactiva el estado de error (borde rojo).
     *
     * @param error {@code true} para marcar el campo como inválido
     */
    public void setError(boolean error) {
        if (this.error != error) {
            this.error = error;
            repaint();
        }
    }

    /** @return {@code true} si el campo está marcado como inválido */
    public boolean isError() {
        return error;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension base = super.getPreferredSize();
        return new Dimension(base.width, Tema.ALTO_CONTROL);
    }

    /** Impide que la distribución encoja el campo por debajo de su alto estándar. */
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(super.getMinimumSize().width, Tema.ALTO_CONTROL);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int radio = Tema.RADIO_CONTROL;
        g2.setColor(isEnabled() ? Tema.SUPERFICIE : Tema.FILA_ALTERNA);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);

        if (icono != null) {
            icono.paintIcon(this, g2, RELLENO_HORIZONTAL, (getHeight() - ANCHO_ICONO) / 2);
        }

        if (getText().isEmpty() && ayuda != null) {
            Insets margen = getInsets();
            g2.setFont(getFont());
            g2.setColor(Tema.TEXTO_TENUE);
            FontMetrics metricas = g2.getFontMetrics();
            int y = (getHeight() - metricas.getHeight()) / 2 + metricas.getAscent();
            g2.drawString(ayuda, margen.left, y);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int radio = Tema.RADIO_CONTROL;
        int ancho = getWidth() - 1;
        int alto = getHeight() - 1;
        Color colorBorde = error ? Tema.PELIGRO : hasFocus() ? Tema.PRIMARIO : Tema.BORDE_CONTROL;

        if (error || hasFocus()) {
            g2.setColor(Tema.conAlfa(colorBorde, 40));
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(1, 1, ancho - 2, alto - 2, radio, radio);
        }
        g2.setColor(colorBorde);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, ancho, alto, radio, radio);
        g2.dispose();
    }
}
