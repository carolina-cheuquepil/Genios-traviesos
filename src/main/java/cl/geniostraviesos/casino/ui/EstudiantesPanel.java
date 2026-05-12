package cl.geniostraviesos.casino.ui;

import cl.geniostraviesos.casino.dao.EstudianteDAO;
import cl.geniostraviesos.casino.model.Estudiante;
import cl.geniostraviesos.casino.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstudiantesPanel extends JPanel {

    private final EstudianteDAO dao = new EstudianteDAO();
    private List<Estudiante> data = new ArrayList<>();
    private final Modelo modelo = new Modelo();
    private final JTable tabla = new JTable(modelo);

    public EstudiantesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JLabel titulo = new JLabel("Estudiantes registrados");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        norte.add(titulo);
        JButton btn = new JButton("Refrescar");
        btn.addActionListener(e -> cargar());
        norte.add(btn);
        add(norte, BorderLayout.NORTH);

        tabla.setRowHeight(24);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        cargar();
    }

    private void cargar() {
        try {
            data = dao.listarTodos();
            modelo.fireTableDataChanged();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private class Modelo extends AbstractTableModel {
        private final String[] cols = {"QR Token", "RUT", "Nombre", "Curso",
                                       "Saldo general", "Almuerzos", "Estado"};

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int row, int col) {
            Estudiante e = data.get(row);
            switch (col) {
                case 0: return e.getQrToken();
                case 1: return e.getRut();
                case 2: return e.getNombreCompleto();
                case 3: return e.getCurso();
                case 4: return Formato.pesos(e.getSaldoGeneral());
                case 5: return e.getSaldoAlmuerzos();
                case 6: return e.isActivo() ? "Activo" : "Bloqueado";
                default: return "";
            }
        }
    }
}
