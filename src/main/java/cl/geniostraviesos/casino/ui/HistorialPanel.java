package cl.geniostraviesos.casino.ui;

import cl.geniostraviesos.casino.dao.EstudianteDAO;
import cl.geniostraviesos.casino.dao.TransaccionDAO;
import cl.geniostraviesos.casino.model.DetalleTransaccion;
import cl.geniostraviesos.casino.model.Estudiante;
import cl.geniostraviesos.casino.model.Transaccion;
import cl.geniostraviesos.casino.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistorialPanel extends JPanel {

    private final TransaccionDAO transaccionDAO = new TransaccionDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();

    private List<Transaccion> transacciones = new ArrayList<>();
    private final Map<Integer, Estudiante> cacheEstudiantes = new HashMap<>();

    private final TablaModel modelo = new TablaModel();
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblDetalle = new JLabel(" ");

    public HistorialPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JLabel titulo = new JLabel("Últimas transacciones");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        norte.add(titulo);
        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargar());
        norte.add(btnRefrescar);
        add(norte, BorderLayout.NORTH);

        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDetalle());
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de la transacción seleccionada"));
        lblDetalle.setVerticalAlignment(JLabel.TOP);
        add(lblDetalle, BorderLayout.SOUTH);

        cargar();
    }

    private void cargar() {
        try {
            transacciones = transaccionDAO.listarRecientes(100);
            cacheEstudiantes.clear();
            for (Transaccion t : transacciones) {
                if (!cacheEstudiantes.containsKey(t.getEstudianteId())) {
                    cacheEstudiantes.put(t.getEstudianteId(),
                            estudianteDAO.buscarPorId(t.getEstudianteId()));
                }
            }
            modelo.fireTableDataChanged();
            lblDetalle.setText(" ");
        } catch (SQLException ex) {
            lblDetalle.setText("Error: " + ex.getMessage());
        }
    }

    private void mostrarDetalle() {
        int row = tabla.getSelectedRow();
        if (row < 0) { lblDetalle.setText(" "); return; }
        Transaccion t = transacciones.get(row);
        StringBuilder sb = new StringBuilder("<html><table style='font-size:12px;'>");
        for (DetalleTransaccion d : t.getDetalles()) {
            sb.append("<tr><td>").append(d.getProductoNombre()).append("</td>")
              .append("<td style='padding-left:14px;'>x").append(d.getCantidad()).append("</td>")
              .append("<td style='padding-left:14px;'>").append(Formato.pesos(d.getPrecioUnitario())).append("</td>")
              .append("<td style='padding-left:14px;'><b>").append(Formato.pesos(d.getSubtotal())).append("</b></td></tr>");
        }
        sb.append("</table></html>");
        lblDetalle.setText(sb.toString());
    }

    private class TablaModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Fecha", "Estudiante", "Curso", "Tipo de pago", "Total"};

        @Override public int getRowCount() { return transacciones.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int row, int col) {
            Transaccion t = transacciones.get(row);
            Estudiante e = cacheEstudiantes.get(t.getEstudianteId());
            switch (col) {
                case 0: return t.getId();
                case 1: return t.getFecha() == null ? "" : t.getFecha().format(Formato.FECHA_HORA);
                case 2: return e == null ? "(desconocido)" : e.getNombreCompleto();
                case 3: return e == null ? "" : e.getCurso();
                case 4: return t.getTipoPago() == null ? "" : t.getTipoPago().getEtiqueta();
                case 5: return Formato.pesos(t.getTotal());
                default: return "";
            }
        }
    }
}
