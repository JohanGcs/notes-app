package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tarjeta de indicador clave (KPI): icono, título, valor destacado y una línea
 * de detalle. Se usa en el tablero para mostrar las estadísticas del curso.
 *
 * @author Johan Camilo Garavito
 */
public class TarjetaIndicador extends PanelTarjeta {

    private static final long serialVersionUID = 1L;

    private final JLabel valor = new JLabel("0");
    private final JLabel detalle = new JLabel(" ");

    /**
     * Crea la tarjeta.
     *
     * @param titulo     título del indicador
     * @param icono      icono representativo
     * @param colorFondo color suave del círculo del icono
     * @param colorIcono color del icono
     */
    public TarjetaIndicador(String titulo, Icono.Tipo icono, Color colorFondo, Color colorIcono) {
        super(new BorderLayout(14, 0), 14);

        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 2));
        textos.setOpaque(false);

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        etiquetaTitulo.setForeground(Tema.TEXTO_SECUNDARIO);

        valor.setFont(Tema.fuente(Font.BOLD, 22));
        valor.setForeground(Tema.TEXTO);

        detalle.setFont(Tema.fuente(Font.PLAIN, 11));
        detalle.setForeground(Tema.TEXTO_TENUE);

        textos.add(etiquetaTitulo);
        textos.add(valor);
        textos.add(detalle);

        JPanel contenedorIcono = new JPanel(new BorderLayout());
        contenedorIcono.setOpaque(false);
        contenedorIcono.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        contenedorIcono.add(new Burbuja(icono, colorFondo, colorIcono, 46), BorderLayout.NORTH);

        add(contenedorIcono, BorderLayout.WEST);
        add(textos, BorderLayout.CENTER);
    }

    /**
     * Actualiza el valor y el detalle.
     *
     * @param nuevoValor   valor destacado
     * @param nuevoDetalle línea de detalle
     */
    public void actualizar(String nuevoValor, String nuevoDetalle) {
        valor.setText(nuevoValor);
        detalle.setText(nuevoDetalle == null || nuevoDetalle.isEmpty() ? " " : nuevoDetalle);
    }
}
