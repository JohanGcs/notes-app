package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Barra inferior de estado. A la izquierda muestra el resultado de la última
 * acción (con un punto de color según su tipo) y lo devuelve a "Listo" pasados
 * unos segundos. A la derecha indica si hay cambios sin guardar.
 *
 * @author Johan Camilo Garavito
 */
public class BarraEstado extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Tiempo que permanece visible un mensaje, en milisegundos. */
    private static final int DURACION_MENSAJE_MS = 6000;

    /** Tipo de mensaje, que determina el color del indicador. */
    public enum Tipo {
        /** Mensaje informativo. */
        INFO(Tema.PRIMARIO),
        /** Operación exitosa. */
        EXITO(Tema.EXITO),
        /** Situación que merece atención. */
        ADVERTENCIA(Tema.ADVERTENCIA),
        /** Operación fallida. */
        ERROR(Tema.PELIGRO);

        private final Color color;

        Tipo(Color color) {
            this.color = color;
        }
    }

    private final JLabel mensaje = new JLabel();
    private final JLabel estadoGuardado = new JLabel();
    private final Timer temporizador;

    /** Crea la barra en estado "Listo". */
    public BarraEstado() {
        super(new BorderLayout());
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(8, 28, 8, 28)));

        mensaje.setFont(Tema.fuente(Font.PLAIN, 12));
        mensaje.setForeground(Tema.TEXTO_SECUNDARIO);
        mensaje.setIconTextGap(8);
        estadoGuardado.setFont(Tema.fuente(Font.BOLD, 12));
        estadoGuardado.setIconTextGap(8);

        add(mensaje, BorderLayout.CENTER);
        add(estadoGuardado, BorderLayout.EAST);

        temporizador = new Timer(DURACION_MENSAJE_MS, e -> mostrarListo());
        temporizador.setRepeats(false);
        mostrarListo();
        setCambiosSinGuardar(false);
    }

    /**
     * Muestra un mensaje temporal.
     *
     * @param texto mensaje
     * @param tipo  tipo del mensaje
     */
    public void mostrar(String texto, Tipo tipo) {
        mensaje.setText(texto);
        mensaje.setIcon(new Punto(tipo.color));
        mensaje.setToolTipText(texto);
        temporizador.restart();
    }

    /**
     * Actualiza el indicador de cambios pendientes.
     *
     * @param pendientes {@code true} si hay cambios sin guardar
     */
    public void setCambiosSinGuardar(boolean pendientes) {
        if (pendientes) {
            estadoGuardado.setText("Cambios sin guardar  ·  Ctrl+S");
            estadoGuardado.setForeground(Tema.ADVERTENCIA_OSCURO);
            estadoGuardado.setIcon(new Punto(Tema.ADVERTENCIA));
        } else {
            estadoGuardado.setText("Todo guardado");
            estadoGuardado.setForeground(Tema.EXITO_OSCURO);
            estadoGuardado.setIcon(new Punto(Tema.EXITO));
        }
    }

    private void mostrarListo() {
        mensaje.setText("Listo");
        mensaje.setIcon(new Punto(Tema.TEXTO_TENUE));
        mensaje.setToolTipText(null);
    }

    /** Pequeño círculo de color usado como indicador. */
    private static final class Punto implements Icon {
        private static final int TAMANO = 8;
        private final Color color;

        Punto(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Tema.suavizar(g.create());
            g2.setColor(color);
            g2.fillOval(x, y, TAMANO, TAMANO);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return TAMANO;
        }

        @Override
        public int getIconHeight() {
            return TAMANO;
        }
    }
}
