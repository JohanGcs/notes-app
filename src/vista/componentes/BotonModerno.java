package vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Botón plano con esquinas redondeadas, estados visuales de cursor encima,
 * presionado, foco y deshabilitado, e icono vectorial opcional.
 *
 * @author Johan Camilo Garavito
 */
public class BotonModerno extends JButton {

    private static final long serialVersionUID = 1L;

    /** Variantes visuales según la importancia de la acción. */
    public enum Variante {
        /** Acción principal: fondo índigo, texto blanco. */
        PRIMARIO,
        /** Acción secundaria: fondo blanco con borde. */
        SECUNDARIO,
        /** Acción destructiva: fondo rojo, texto blanco. */
        PELIGRO,
        /** Acción sobre el encabezado de color: blanco translúcido. */
        TRANSLUCIDO,
        /** Acción destacada sobre el encabezado de color: fondo blanco, texto índigo. */
        CLARO
    }

    private final Variante variante;

    /**
     * Crea un botón.
     *
     * @param texto    texto visible
     * @param variante estilo del botón
     * @param icono    icono a la izquierda del texto, o {@code null}
     */
    public BotonModerno(String texto, Variante variante, Icono.Tipo icono) {
        super(texto);
        this.variante = variante;
        setFont(Tema.fuente(Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        setIconTextGap(8);
        if (icono != null) {
            setIcon(new Icono(icono, 16, null));
        }
        actualizarColorTexto();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension base = super.getPreferredSize();
        return new Dimension(base.width, Math.max(base.height, Tema.ALTO_CONTROL));
    }

    /** Impide que la distribución encoja el botón por debajo de su alto estándar. */
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(super.getMinimumSize().width, Tema.ALTO_CONTROL);
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        actualizarColorTexto();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        ButtonModel modelo = getModel();
        boolean encima = modelo.isRollover();
        boolean presionado = modelo.isPressed() && modelo.isArmed();
        int ancho = getWidth();
        int alto = getHeight();
        int radio = Tema.RADIO_CONTROL;

        if (!isEnabled()) {
            g2.setColor(variante == Variante.TRANSLUCIDO ? Tema.conAlfa(Color.WHITE, 25) : new Color(0xF2F4F7));
            g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
        } else {
            switch (variante) {
                case SECUNDARIO -> {
                    g2.setColor(presionado ? new Color(0xEAECF0) : encima ? Tema.FILA_ALTERNA : Tema.SUPERFICIE);
                    g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
                    g2.setColor(encima ? Tema.TEXTO_TENUE : Tema.BORDE_CONTROL);
                    g2.drawRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
                }
                case TRANSLUCIDO -> {
                    g2.setColor(Tema.conAlfa(Color.WHITE, presionado ? 70 : encima ? 50 : 30));
                    g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
                    g2.setColor(Tema.conAlfa(Color.WHITE, 90));
                    g2.drawRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
                }
                case CLARO -> {
                    g2.setColor(presionado ? new Color(0xE0E7FF) : encima ? Tema.PRIMARIO_SUAVE : Color.WHITE);
                    g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
                }
                default -> {
                    Color base = variante == Variante.PELIGRO ? Tema.PELIGRO : Tema.PRIMARIO;
                    Color oscuro = variante == Variante.PELIGRO ? Tema.PELIGRO_OSCURO : Tema.PRIMARIO_OSCURO;
                    g2.setColor(presionado ? oscuro : encima ? Tema.mezclar(base, oscuro, 0.4) : base);
                    g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
                }
            }
        }

        if (hasFocus() && isEnabled()) {
            g2.setColor(Tema.conAlfa(variante == Variante.TRANSLUCIDO || variante == Variante.CLARO
                    ? Color.WHITE : Tema.PRIMARIO, 120));
            g2.drawRoundRect(1, 1, ancho - 3, alto - 3, radio, radio);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private void actualizarColorTexto() {
        if (variante == null) {
            return; // Llamado por el constructor de JButton antes de asignar la variante.
        }
        if (!isEnabled()) {
            setForeground(variante == Variante.TRANSLUCIDO ? Tema.conAlfa(Color.WHITE, 120) : Tema.TEXTO_TENUE);
            return;
        }
        switch (variante) {
            case SECUNDARIO -> setForeground(Tema.TEXTO);
            case CLARO -> setForeground(Tema.PRIMARIO);
            default -> setForeground(Color.WHITE);
        }
    }
}
