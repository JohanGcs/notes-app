package vista.tabla;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;

import modelo.Estudiante;
import servicio.CalculadoraNotas;
import util.Formato;
import vista.componentes.Tema;

/**
 * Tabla de estudiantes con estilo moderno, ordenamiento por cualquier columna,
 * filtro de búsqueda (sin distinguir mayúsculas ni tildes) y un mensaje
 * centrado cuando no hay filas que mostrar.
 *
 * <p>La tabla traduce siempre los índices de la vista a los del modelo, por lo
 * que la selección sigue siendo correcta aunque esté ordenada o filtrada.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class TablaEstudiantes extends JTable {

    private static final long serialVersionUID = 1L;

    /** Color de fondo de la fila seleccionada. */
    private static final Color SELECCION = Tema.PRIMARIO_SUAVE;

    private final ModeloTablaEstudiantes modelo;
    private final transient TableRowSorter<ModeloTablaEstudiantes> ordenador;
    private String filtroActual = "";

    /**
     * Crea la tabla.
     *
     * @param calculadora calculadora de definitivas y estados
     */
    public TablaEstudiantes(CalculadoraNotas calculadora) {
        this.modelo = new ModeloTablaEstudiantes(calculadora);
        setModel(modelo);

        ordenador = new TableRowSorter<>(modelo);
        ordenador.setComparator(ModeloTablaEstudiantes.COL_ESTUDIANTE,
                Comparator.comparing((Estudiante e) -> Formato.paraBusqueda(e.getNombreCompleto())));
        ordenador.setComparator(ModeloTablaEstudiantes.COL_CODIGO, String.CASE_INSENSITIVE_ORDER);
        setRowSorter(ordenador);

        configurarAspecto();
        configurarColumnas();
    }

    /**
     * Reemplaza los datos mostrados, conservando el orden y el filtro activos.
     *
     * @param estudiantes estudiantes a mostrar
     */
    public void setEstudiantes(List<Estudiante> estudiantes) {
        modelo.setEstudiantes(estudiantes);
    }

    /**
     * Filtra las filas por código o nombre completo.
     *
     * @param texto texto buscado; vacío muestra todas las filas
     */
    public void filtrar(String texto) {
        filtroActual = Formato.paraBusqueda(texto);
        if (filtroActual.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(new RowFilter<ModeloTablaEstudiantes, Integer>() {
                @Override
                public boolean include(Entry<? extends ModeloTablaEstudiantes, ? extends Integer> entrada) {
                    Estudiante e = entrada.getModel().getEstudiante(entrada.getIdentifier());
                    return Formato.paraBusqueda(e.getCodigo()).contains(filtroActual)
                            || Formato.paraBusqueda(e.getNombreCompleto()).contains(filtroActual);
                }
            });
        }
        repaint();
    }

    /** @return el estudiante seleccionado, o vacío si no hay selección */
    public Optional<Estudiante> getSeleccionado() {
        int filaVista = getSelectedRow();
        if (filaVista < 0) {
            return Optional.empty();
        }
        return Optional.of(modelo.getEstudiante(convertRowIndexToModel(filaVista)));
    }

    /**
     * Selecciona la fila de un estudiante y la hace visible.
     *
     * @param codigo código del estudiante
     */
    public void seleccionar(String codigo) {
        String clave = Estudiante.claveDe(codigo);
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            if (modelo.getEstudiante(fila).getClave().equals(clave)) {
                int filaVista = convertRowIndexToView(fila);
                if (filaVista >= 0) {
                    setRowSelectionInterval(filaVista, filaVista);
                    scrollRectToVisible(getCellRect(filaVista, 0, true));
                }
                return;
            }
        }
    }

    /** @return número total de estudiantes en el modelo */
    public int getTotal() {
        return modelo.getRowCount();
    }

    /** @return número de filas visibles tras aplicar el filtro */
    public int getVisibles() {
        return getRowCount();
    }

    /**
     * Calcula el fondo de una fila: color de selección o filas alternas.
     *
     * @param fila         índice de fila en la vista
     * @param seleccionada si la fila está seleccionada
     * @return el color de fondo
     */
    static Color fondoFila(int fila, boolean seleccionada) {
        if (seleccionada) {
            return SELECCION;
        }
        return fila % 2 == 0 ? Tema.SUPERFICIE : Tema.FILA_ALTERNA;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() > 0) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(g.create());
        boolean hayFiltro = !filtroActual.isEmpty() && modelo.getRowCount() > 0;
        String titulo = hayFiltro ? "Sin resultados" : "Aún no hay estudiantes";
        String detalle = hayFiltro
                ? "Ningún estudiante coincide con la búsqueda."
                : "Completa el formulario y pulsa «Agregar estudiante».";

        int centroY = Math.max(getParent() == null ? getHeight() : getParent().getHeight(), 160) / 2 - 20;
        g2.setFont(Tema.fuente(Font.BOLD, 15));
        FontMetrics m = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO_SECUNDARIO);
        g2.drawString(titulo, (getWidth() - m.stringWidth(titulo)) / 2, centroY);

        g2.setFont(Tema.fuente(Font.PLAIN, 13));
        m = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO_TENUE);
        g2.drawString(detalle, (getWidth() - m.stringWidth(detalle)) / 2, centroY + 24);
        g2.dispose();
    }

    private void configurarAspecto() {
        setRowHeight(44);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(Tema.SUPERFICIE);
        setForeground(Tema.TEXTO);
        setSelectionBackground(SELECCION);
        setSelectionForeground(Tema.TEXTO);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setBorder(BorderFactory.createEmptyBorder());
        setFocusable(true);
        setAutoCreateRowSorter(false);

        JTableHeader cabecera = getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setDefaultRenderer(new RenderizadorCabecera());
        cabecera.setPreferredSize(new Dimension(0, 40));
        cabecera.setBackground(Tema.FILA_ALTERNA);
        cabecera.setBorder(BorderFactory.createEmptyBorder());
    }

    private void configurarColumnas() {
        TableColumnModel columnas = getColumnModel();
        RenderizadorCelda texto = new RenderizadorCelda(false);
        RenderizadorCelda definitiva = new RenderizadorCelda(true);

        columnas.getColumn(ModeloTablaEstudiantes.COL_CODIGO).setCellRenderer(texto);
        columnas.getColumn(ModeloTablaEstudiantes.COL_ESTUDIANTE).setCellRenderer(new RenderizadorEstudiante());
        columnas.getColumn(ModeloTablaEstudiantes.COL_PARCIAL_1).setCellRenderer(texto);
        columnas.getColumn(ModeloTablaEstudiantes.COL_PARCIAL_2).setCellRenderer(texto);
        columnas.getColumn(ModeloTablaEstudiantes.COL_FINAL).setCellRenderer(texto);
        columnas.getColumn(ModeloTablaEstudiantes.COL_DEFINITIVA).setCellRenderer(definitiva);
        columnas.getColumn(ModeloTablaEstudiantes.COL_ESTADO).setCellRenderer(new RenderizadorEstado());

        int[] anchos = {120, 260, 90, 90, 90, 100, 130};
        for (int i = 0; i < anchos.length; i++) {
            columnas.getColumn(i).setPreferredWidth(anchos[i]);
        }
        columnas.getColumn(ModeloTablaEstudiantes.COL_ESTADO).setMinWidth(120);
    }
}
