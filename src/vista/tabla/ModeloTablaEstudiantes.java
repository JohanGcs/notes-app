package vista.tabla;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.table.AbstractTableModel;

import modelo.EstadoAcademico;
import modelo.Estudiante;
import servicio.CalculadoraNotas;

/**
 * Modelo de datos de la tabla de estudiantes.
 *
 * <p>Expone cada nota como {@link Double} y el estado como
 * {@link EstadoAcademico}, de modo que la tabla ordene por valor numérico y no
 * alfabéticamente. La columna del estudiante entrega el objeto completo para que
 * su renderizador pueda dibujar el avatar y el nombre.</p>
 *
 * @author Johan Camilo Garavito
 */
public final class ModeloTablaEstudiantes extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    /** Columna del código. */
    public static final int COL_CODIGO = 0;
    /** Columna del estudiante (avatar y nombre completo). */
    public static final int COL_ESTUDIANTE = 1;
    /** Columna del primer parcial. */
    public static final int COL_PARCIAL_1 = 2;
    /** Columna del segundo parcial. */
    public static final int COL_PARCIAL_2 = 3;
    /** Columna del examen final. */
    public static final int COL_FINAL = 4;
    /** Columna de la definitiva. */
    public static final int COL_DEFINITIVA = 5;
    /** Columna del estado académico. */
    public static final int COL_ESTADO = 6;

    private static final String[] COLUMNAS = {
        "Código", "Estudiante", "Parcial 1", "Parcial 2", "Final", "Definitiva", "Estado"
    };

    private final transient CalculadoraNotas calculadora;
    private transient List<Estudiante> estudiantes = new ArrayList<>();

    /**
     * Crea el modelo vacío.
     *
     * @param calculadora calculadora de definitivas y estados
     */
    public ModeloTablaEstudiantes(CalculadoraNotas calculadora) {
        this.calculadora = Objects.requireNonNull(calculadora, "calculadora");
    }

    /**
     * Reemplaza los datos mostrados.
     *
     * @param nuevos estudiantes a mostrar
     */
    public void setEstudiantes(List<Estudiante> nuevos) {
        estudiantes = new ArrayList<>(nuevos);
        fireTableDataChanged();
    }

    /**
     * @param fila índice de fila en el modelo (no en la vista)
     * @return el estudiante de esa fila
     */
    public Estudiante getEstudiante(int fila) {
        return estudiantes.get(fila);
    }

    @Override
    public int getRowCount() {
        return estudiantes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return switch (columna) {
            case COL_CODIGO -> String.class;
            case COL_ESTUDIANTE -> Estudiante.class;
            case COL_ESTADO -> EstadoAcademico.class;
            default -> Double.class;
        };
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Estudiante e = estudiantes.get(fila);
        return switch (columna) {
            case COL_CODIGO -> e.getCodigo();
            case COL_ESTUDIANTE -> e;
            case COL_PARCIAL_1 -> e.getParcial1();
            case COL_PARCIAL_2 -> e.getParcial2();
            case COL_FINAL -> e.getExamenFinal();
            case COL_DEFINITIVA -> calculadora.calcularDefinitiva(e);
            case COL_ESTADO -> calculadora.determinarEstado(e);
            default -> throw new IndexOutOfBoundsException("Columna inexistente: " + columna);
        };
    }
}
