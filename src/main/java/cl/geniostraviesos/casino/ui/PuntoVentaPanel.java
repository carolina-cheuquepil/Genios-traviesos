package cl.geniostraviesos.casino.ui;

import cl.geniostraviesos.casino.dao.EstudianteDAO;
import cl.geniostraviesos.casino.dao.ProductoDAO;
import cl.geniostraviesos.casino.model.Estudiante;
import cl.geniostraviesos.casino.model.ItemCarrito;
import cl.geniostraviesos.casino.model.Producto;
import cl.geniostraviesos.casino.model.TipoPago;
import cl.geniostraviesos.casino.service.ResultadoVenta;
import cl.geniostraviesos.casino.service.VentaService;
import cl.geniostraviesos.casino.util.Formato;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PuntoVentaPanel extends JPanel {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaService ventaService = new VentaService();

    private Estudiante estudianteActual;
    private final List<ItemCarrito> carrito = new ArrayList<>();

    // Componentes
    private final JTextField txtQr = new JTextField();
    private final JLabel lblNombre = new JLabel("—");
    private final JLabel lblCurso = new JLabel("—");
    private final JLabel lblRut = new JLabel("—");
    private final JLabel lblSaldoGeneral = new JLabel("—");
    private final JLabel lblSaldoAlmuerzos = new JLabel("—");
    private final JLabel lblEstado = new JLabel("Sin estudiante seleccionado");

    private final JComboBox<String> cmbCategoria = new JComboBox<>(
            new String[]{"TODOS", Producto.CAT_ALMUERZO, Producto.CAT_COLACION,
                         Producto.CAT_BEBIDA, Producto.CAT_GOLOSINA});
    private final JPanel panelProductos = new JPanel(new GridLayout(0, 3, 8, 8));

    private final CarritoTableModel modeloCarrito = new CarritoTableModel();
    private final JTable tablaCarrito = new JTable(modeloCarrito);
    private final JLabel lblTotal = new JLabel("$0");

    private final JRadioButton rbSaldo = new JRadioButton("Pagar con saldo general", true);
    private final JRadioButton rbAlmuerzo = new JRadioButton("Canjear almuerzo prepagado");

    private final JButton btnCobrar = new JButton("Cobrar");
    private final JButton btnCancelar = new JButton("Cancelar venta");

    public PuntoVentaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(crearPanelEstudiante(), BorderLayout.NORTH);
        add(crearPanelProductos(), BorderLayout.CENTER);
        add(crearPanelCarrito(), BorderLayout.EAST);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        cargarProductos();
        actualizarEstadoBotones();
    }

    // -------- Cabecera con búsqueda y datos del estudiante --------
    private JPanel crearPanelEstudiante() {
        JPanel cont = new JPanel(new BorderLayout(10, 8));
        cont.setBorder(BorderFactory.createTitledBorder("1. Identificación del estudiante"));

        // Línea de búsqueda
        JPanel buscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel lbl = new JLabel("Escanea el QR (o digita el código):");
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
        buscar.add(lbl);
        txtQr.setPreferredSize(new Dimension(220, 28));
        txtQr.addActionListener(e -> buscarEstudiante());
        buscar.add(txtQr);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarEstudiante());
        buscar.add(btnBuscar);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarPantalla());
        buscar.add(btnLimpiar);

        cont.add(buscar, BorderLayout.NORTH);

        // Datos del estudiante
        JPanel datos = new JPanel(new GridLayout(2, 5, 12, 6));
        datos.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        datos.add(etiquetaCampo("Nombre"));
        datos.add(etiquetaCampo("Curso"));
        datos.add(etiquetaCampo("RUT"));
        datos.add(etiquetaCampo("Saldo general"));
        datos.add(etiquetaCampo("Almuerzos prepagados"));

        for (JLabel l : new JLabel[]{lblNombre, lblCurso, lblRut, lblSaldoGeneral, lblSaldoAlmuerzos}) {
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        }
        datos.add(lblNombre);
        datos.add(lblCurso);
        datos.add(lblRut);
        datos.add(lblSaldoGeneral);
        datos.add(lblSaldoAlmuerzos);

        cont.add(datos, BorderLayout.CENTER);

        lblEstado.setForeground(new Color(120, 30, 30));
        lblEstado.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        cont.add(lblEstado, BorderLayout.SOUTH);

        return cont;
    }

    private JLabel etiquetaCampo(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(new Color(90, 90, 90));
        l.setFont(l.getFont().deriveFont(Font.PLAIN, 11f));
        return l;
    }

    // -------- Catálogo de productos --------
    private JPanel crearPanelProductos() {
        JPanel cont = new JPanel(new BorderLayout(8, 8));
        cont.setBorder(BorderFactory.createTitledBorder("2. Productos"));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        barra.add(new JLabel("Categoría:"));
        cmbCategoria.addActionListener(e -> cargarProductos());
        barra.add(cmbCategoria);
        cont.add(barra, BorderLayout.NORTH);

        panelProductos.setBackground(new Color(248, 248, 252));
        JScrollPane sp = new JScrollPane(panelProductos);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        cont.add(sp, BorderLayout.CENTER);

        return cont;
    }

    private void cargarProductos() {
        panelProductos.removeAll();
        try {
            String cat = (String) cmbCategoria.getSelectedItem();
            List<Producto> productos = "TODOS".equals(cat)
                    ? productoDAO.listarActivos()
                    : productoDAO.listarPorCategoria(cat);
            for (Producto p : productos) {
                panelProductos.add(crearBotonProducto(p));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        panelProductos.revalidate();
        panelProductos.repaint();
    }

    private JButton crearBotonProducto(Producto p) {
        JButton b = new JButton("<html><div style='text-align:center;'>" +
                "<b>" + p.getNombre() + "</b><br>" +
                "<span style='color:#444;font-size:11px;'>" + p.getCategoria() + "</span><br>" +
                "<span style='color:#1e3a8a;font-size:14px;'>" + Formato.pesos(p.getPrecio()) + "</span><br>" +
                "<span style='color:#777;font-size:10px;'>Stock: " + p.getStock() + "</span>" +
                "</div></html>");
        b.setPreferredSize(new Dimension(160, 96));
        b.setBackground(colorPorCategoria(p.getCategoria()));
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.addActionListener(e -> agregarAlCarrito(p));
        return b;
    }

    private Color colorPorCategoria(String cat) {
        switch (cat) {
            case Producto.CAT_ALMUERZO: return new Color(220, 252, 231);
            case Producto.CAT_COLACION: return new Color(254, 243, 199);
            case Producto.CAT_BEBIDA:   return new Color(219, 234, 254);
            case Producto.CAT_GOLOSINA: return new Color(252, 231, 243);
            default: return Color.WHITE;
        }
    }

    // -------- Carrito --------
    private JPanel crearPanelCarrito() {
        JPanel cont = new JPanel(new BorderLayout(6, 6));
        cont.setBorder(BorderFactory.createTitledBorder("3. Carrito"));
        cont.setPreferredSize(new Dimension(380, 200));

        tablaCarrito.setRowHeight(26);
        tablaCarrito.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        tablaCarrito.getColumnModel().getColumn(1).setCellRenderer(right);
        tablaCarrito.getColumnModel().getColumn(2).setCellRenderer(right);
        tablaCarrito.getColumnModel().getColumn(3).setCellRenderer(right);
        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(160);
        cont.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        JButton btnMas = new JButton("+1");
        JButton btnMenos = new JButton("-1");
        JButton btnQuitar = new JButton("Quitar");
        btnMas.addActionListener(e -> cambiarCantidad(+1));
        btnMenos.addActionListener(e -> cambiarCantidad(-1));
        btnQuitar.addActionListener(e -> quitarSeleccionado());
        acciones.add(btnMas); acciones.add(btnMenos); acciones.add(btnQuitar);
        cont.add(acciones, BorderLayout.NORTH);

        return cont;
    }

    // -------- Panel inferior: total, tipo de pago, acciones --------
    private JPanel crearPanelInferior() {
        JPanel cont = new JPanel(new BorderLayout(10, 6));
        cont.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));

        // Tipo de pago
        JPanel pago = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pago.setBorder(BorderFactory.createTitledBorder("4. Tipo de pago"));
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbSaldo); grupo.add(rbAlmuerzo);
        pago.add(rbSaldo);
        pago.add(rbAlmuerzo);
        cont.add(pago, BorderLayout.WEST);

        // Total
        JPanel pTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JLabel lblT = new JLabel("Total a pagar:");
        lblT.setFont(lblT.getFont().deriveFont(Font.BOLD, 14f));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 22f));
        lblTotal.setForeground(new Color(30, 58, 138));
        pTotal.add(lblT);
        pTotal.add(Box.createHorizontalStrut(4));
        pTotal.add(lblTotal);
        cont.add(pTotal, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        btnCancelar.addActionListener(e -> cancelarVenta());
        btnCobrar.setBackground(new Color(22, 163, 74));
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.setFont(btnCobrar.getFont().deriveFont(Font.BOLD, 14f));
        btnCobrar.addActionListener(e -> cobrar());
        botones.add(btnCancelar);
        botones.add(btnCobrar);
        cont.add(botones, BorderLayout.EAST);

        return cont;
    }

    // -------- Lógica de eventos --------
    private void buscarEstudiante() {
        String qr = txtQr.getText().trim();
        if (qr.isEmpty()) {
            lblEstado.setText("Ingresa un código QR para identificar al estudiante.");
            return;
        }
        try {
            Estudiante e = estudianteDAO.buscarPorQr(qr);
            if (e == null) {
                limpiarPantalla();
                lblEstado.setText("Tarjeta no encontrada: " + qr);
                return;
            }
            if (!e.isActivo()) {
                limpiarPantalla();
                lblEstado.setText("Tarjeta bloqueada o inactiva.");
                return;
            }
            estudianteActual = e;
            actualizarDatosEstudiante();
            lblEstado.setForeground(new Color(20, 100, 30));
            lblEstado.setText("Estudiante identificado correctamente.");
            actualizarEstadoBotones();
        } catch (SQLException ex) {
            lblEstado.setText("Error consultando estudiante: " + ex.getMessage());
        }
    }

    private void actualizarDatosEstudiante() {
        if (estudianteActual == null) {
            lblNombre.setText("—"); lblCurso.setText("—"); lblRut.setText("—");
            lblSaldoGeneral.setText("—"); lblSaldoAlmuerzos.setText("—");
        } else {
            lblNombre.setText(estudianteActual.getNombreCompleto());
            lblCurso.setText(estudianteActual.getCurso());
            lblRut.setText(estudianteActual.getRut());
            lblSaldoGeneral.setText(Formato.pesos(estudianteActual.getSaldoGeneral()));
            lblSaldoAlmuerzos.setText(String.valueOf(estudianteActual.getSaldoAlmuerzos()));
        }
    }

    private void agregarAlCarrito(Producto p) {
        if (estudianteActual == null) {
            lblEstado.setForeground(new Color(120, 30, 30));
            lblEstado.setText("Primero identifica al estudiante con su QR.");
            return;
        }
        if (p.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Producto sin stock disponible.",
                    "Sin stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (ItemCarrito it : carrito) {
            if (it.getProducto().getId() == p.getId()) {
                it.setCantidad(it.getCantidad() + 1);
                modeloCarrito.fireTableDataChanged();
                actualizarTotal();
                return;
            }
        }
        carrito.add(new ItemCarrito(p, 1));
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        actualizarEstadoBotones();
    }

    private void cambiarCantidad(int delta) {
        int row = tablaCarrito.getSelectedRow();
        if (row < 0) return;
        ItemCarrito it = carrito.get(row);
        int nueva = it.getCantidad() + delta;
        if (nueva <= 0) {
            carrito.remove(row);
        } else {
            it.setCantidad(nueva);
        }
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        actualizarEstadoBotones();
    }

    private void quitarSeleccionado() {
        int row = tablaCarrito.getSelectedRow();
        if (row < 0) return;
        carrito.remove(row);
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        actualizarEstadoBotones();
    }

    private void actualizarTotal() {
        int total = 0;
        for (ItemCarrito it : carrito) total += it.getSubtotal();
        lblTotal.setText(Formato.pesos(total));
    }

    private void cobrar() {
        if (estudianteActual == null || carrito.isEmpty()) return;
        TipoPago tipo = rbSaldo.isSelected() ? TipoPago.SALDO : TipoPago.PREPAGO_ALMUERZO;
        ResultadoVenta r = ventaService.vender(estudianteActual.getId(), carrito, tipo);
        if (!r.isExito()) {
            JOptionPane.showMessageDialog(this, r.getMensaje(),
                    "Venta rechazada", JOptionPane.WARNING_MESSAGE);
            return;
        }
        mostrarTicket(r);
        // Refrescar saldos del estudiante
        try {
            estudianteActual = estudianteDAO.buscarPorId(estudianteActual.getId());
            actualizarDatosEstudiante();
        } catch (SQLException ignore) { }
        carrito.clear();
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        cargarProductos();
        actualizarEstadoBotones();
    }

    private void cancelarVenta() {
        carrito.clear();
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        actualizarEstadoBotones();
    }

    private void limpiarPantalla() {
        estudianteActual = null;
        txtQr.setText("");
        actualizarDatosEstudiante();
        carrito.clear();
        modeloCarrito.fireTableDataChanged();
        actualizarTotal();
        lblEstado.setForeground(new Color(120, 30, 30));
        lblEstado.setText("Sin estudiante seleccionado");
        actualizarEstadoBotones();
        txtQr.requestFocusInWindow();
    }

    private void actualizarEstadoBotones() {
        boolean hay = estudianteActual != null && !carrito.isEmpty();
        btnCobrar.setEnabled(hay);
        btnCancelar.setEnabled(!carrito.isEmpty());
    }

    private void mostrarTicket(ResultadoVenta r) {
        StringBuilder sb = new StringBuilder();
        sb.append("VENTA REGISTRADA\n");
        sb.append("Tx #").append(r.getTransaccionId()).append("\n\n");
        for (ItemCarrito it : carrito) {
            sb.append(String.format("  %-22s x%d   %s%n",
                    abreviar(it.getProducto().getNombre(), 22),
                    it.getCantidad(),
                    Formato.pesos(it.getSubtotal())));
        }
        sb.append("\nTotal: ").append(Formato.pesos(r.getTotalCobrado())).append("\n");
        sb.append("Saldo restante: ").append(Formato.pesos(r.getSaldoGeneralRestante())).append("\n");
        sb.append("Almuerzos restantes: ").append(r.getSaldoAlmuerzosRestantes());
        JOptionPane.showMessageDialog(this, sb.toString(), "Comprobante", JOptionPane.INFORMATION_MESSAGE);
    }

    private String abreviar(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + "…";
    }

    // -------- Tabla del carrito --------
    private class CarritoTableModel extends AbstractTableModel {
        private final String[] cols = {"Producto", "Precio", "Cant.", "Subtotal"};

        @Override public int getRowCount() { return carrito.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int row, int col) {
            ItemCarrito it = carrito.get(row);
            switch (col) {
                case 0: return it.getProducto().getNombre();
                case 1: return Formato.pesos(it.getProducto().getPrecio());
                case 2: return it.getCantidad();
                case 3: return Formato.pesos(it.getSubtotal());
                default: return "";
            }
        }
    }
}
