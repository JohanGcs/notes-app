package vista.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

import modelo.EstadoAcademico;

/**
 * Sistema de diseño de NotasApp: paleta de colores, tipografía, medidas y
 * utilidades de dibujo compartidas por todos los componentes.
 *
 * <p>Centralizar estos valores garantiza una apariencia coherente y permite
 * cambiar el aspecto de toda la aplicación desde un solo archivo.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class Tema {

    // ---------------------------------------------------------------- Marca
    /** Color principal (índigo). */
    public static final Color PRIMARIO = new Color(0x4F46E5);
    /** Variante oscura del principal, para estados presionados. */
    public static final Color PRIMARIO_OSCURO = new Color(0x3730A3);
    /** Variante muy clara del principal, para fondos de realce y selección. */
    public static final Color PRIMARIO_SUAVE = new Color(0xEEF2FF);
    /** Color de acento (violeta) usado en degradados. */
    public static final Color ACENTO = new Color(0x7C3AED);

    // ---------------------------------------------------------------- Neutros
    /** Fondo general de la ventana. */
    public static final Color FONDO = new Color(0xF4F6FB);
    /** Superficie de tarjetas. */
    public static final Color SUPERFICIE = Color.WHITE;
    /** Bordes y divisores sutiles. */
    public static final Color BORDE = new Color(0xE4E7EC);
    /** Bordes de controles interactivos. */
    public static final Color BORDE_CONTROL = new Color(0xD0D5DD);
    /** Texto principal. */
    public static final Color TEXTO = new Color(0x101828);
    /** Texto secundario (etiquetas, subtítulos). */
    public static final Color TEXTO_SECUNDARIO = new Color(0x475467);
    /** Texto tenue (pistas, marcadores de posición). */
    public static final Color TEXTO_TENUE = new Color(0x98A2B3);
    /** Fondo de filas alternas y cabeceras de tabla. */
    public static final Color FILA_ALTERNA = new Color(0xF9FAFB);

    // ---------------------------------------------------------------- Estados
    /** Éxito / aprobado. */
    public static final Color EXITO = new Color(0x12B76A);
    /** Texto sobre fondo de éxito. */
    public static final Color EXITO_OSCURO = new Color(0x027A48);
    /** Fondo de éxito. */
    public static final Color EXITO_SUAVE = new Color(0xECFDF3);
    /** Peligro / reprobado / error. */
    public static final Color PELIGRO = new Color(0xF04438);
    /** Texto sobre fondo de peligro. */
    public static final Color PELIGRO_OSCURO = new Color(0xB42318);
    /** Fondo de peligro. */
    public static final Color PELIGRO_SUAVE = new Color(0xFEF3F2);
    /** Advertencia. */
    public static final Color ADVERTENCIA = new Color(0xF79009);
    /** Texto sobre fondo de advertencia. */
    public static final Color ADVERTENCIA_OSCURO = new Color(0xB54708);
    /** Fondo de advertencia. */
    public static final Color ADVERTENCIA_SUAVE = new Color(0xFFFAEB);

    // ---------------------------------------------------------------- Medidas
    /** Radio de esquina de las tarjetas. */
    public static final int RADIO_TARJETA = 16;
    /** Radio de esquina de botones y campos. */
    public static final int RADIO_CONTROL = 10;
    /** Alto estándar de botones y campos. */
    public static final int ALTO_CONTROL = 38;

    /** Familias tipográficas preferidas, en orden. */
    private static final List<String> FAMILIAS_PREFERIDAS =
            Arrays.asList("Segoe UI", "Inter", "Helvetica Neue", "Roboto", "Ubuntu", "Arial");

    /** Familia tipográfica elegida en tiempo de ejecución. */
    private static final String FAMILIA = elegirFamilia();

    /** Evita instalar los valores globales más de una vez. */
    private static boolean instalado;

    private Tema() {
    }

    /**
     * Instala los valores globales de Swing: apariencia del sistema, tipografía,
     * colores de diálogos y textos de botones en español. Es idempotente.
     */
    public static synchronized void instalar() {
        if (instalado) {
            return;
        }
        instalado = true;
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // Si la apariencia del sistema no está disponible se conserva la de Java.
        }

        FontUIResource base = new FontUIResource(fuente(Font.PLAIN, 13));
        for (String clave : new String[]{"Label.font", "Button.font", "TextField.font",
                "Table.font", "TableHeader.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ToolTip.font", "List.font", "FileChooser.listFont"}) {
            UIManager.put(clave, base);
        }
        UIManager.put("OptionPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Panel.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());

        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("FileChooser.saveButtonText", "Guardar");
        UIManager.put("FileChooser.cancelButtonText", "Cancelar");
        UIManager.put("FileChooser.saveDialogTitleText", "Guardar como");
        UIManager.put("FileChooser.fileNameLabelText", "Nombre:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Tipo:");
        UIManager.put("FileChooser.saveInLabelText", "Guardar en:");
    }

    /**
     * Crea una fuente con la familia de la aplicación.
     *
     * @param estilo {@link Font#PLAIN}, {@link Font#BOLD}, ...
     * @param tamano tamaño en puntos
     * @return la fuente
     */
    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    /**
     * Activa el suavizado de bordes y texto.
     *
     * @param g contexto gráfico
     * @return el mismo contexto como {@link Graphics2D}
     */
    public static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /**
     * @param color color base
     * @param alfa  opacidad de 0 a 255
     * @return el color con la opacidad indicada
     */
    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

    /**
     * Mezcla dos colores.
     *
     * @param a          primer color
     * @param b          segundo color
     * @param proporcion peso del segundo color, de 0 a 1
     * @return el color intermedio
     */
    public static Color mezclar(Color a, Color b, double proporcion) {
        double p = Math.max(0, Math.min(1, proporcion));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * p),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * p),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * p));
    }

    /**
     * @param estado estado académico
     * @return color de fondo del chip del estado
     */
    public static Color fondoEstado(EstadoAcademico estado) {
        return estado == EstadoAcademico.APROBADO ? EXITO_SUAVE : PELIGRO_SUAVE;
    }

    /**
     * @param estado estado académico
     * @return color de texto del chip del estado
     */
    public static Color textoEstado(EstadoAcademico estado) {
        return estado == EstadoAcademico.APROBADO ? EXITO_OSCURO : PELIGRO_OSCURO;
    }

    /**
     * Crea una etiqueta de formulario.
     *
     * @param texto texto de la etiqueta
     * @return la etiqueta con el estilo de la aplicación
     */
    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, 12));
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /**
     * Crea un título de sección.
     *
     * @param texto  texto del título
     * @param tamano tamaño en puntos
     * @return la etiqueta con el estilo de título
     */
    public static JLabel titulo(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, tamano));
        etiqueta.setForeground(TEXTO);
        return etiqueta;
    }

    /**
     * Crea un subtítulo descriptivo.
     *
     * @param texto texto del subtítulo
     * @return la etiqueta con el estilo de subtítulo
     */
    public static JLabel subtitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.PLAIN, 12));
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /**
     * Escapa los caracteres especiales de HTML de un texto de usuario, para
     * mostrarlo con seguridad dentro de una etiqueta con formato HTML.
     *
     * @param texto texto a escapar
     * @return el texto escapado, nunca {@code null}
     */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String elegirFamilia() {
        try {
            List<String> disponibles = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            for (String familia : FAMILIAS_PREFERIDAS) {
                if (disponibles.contains(familia)) {
                    return familia;
                }
            }
        } catch (RuntimeException e) {
            // Entornos sin fuentes instaladas: se usa la lógica de Java.
        }
        return Font.SANS_SERIF;
    }
}
