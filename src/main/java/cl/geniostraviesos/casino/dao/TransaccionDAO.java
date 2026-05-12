package cl.geniostraviesos.casino.dao;

import cl.geniostraviesos.casino.db.Database;
import cl.geniostraviesos.casino.model.DetalleTransaccion;
import cl.geniostraviesos.casino.model.ItemCarrito;
import cl.geniostraviesos.casino.model.TipoPago;
import cl.geniostraviesos.casino.model.Transaccion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransaccionDAO {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Inserta la transacción y sus detalles. Devuelve el ID asignado.
     * NOTA: el manejo de saldo y stock lo realiza VentaService dentro de la misma operación lógica.
     */
    public int insertar(Connection conn, int estudianteId, TipoPago tipo, int total,
                        List<ItemCarrito> items) throws SQLException {
        String insTx = "INSERT INTO transaccion (estudiante_id, fecha, tipo_pago, total) VALUES (?, ?, ?, ?)";
        int txId;
        try (PreparedStatement ps = conn.prepareStatement(insTx, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, estudianteId);
            ps.setString(2, LocalDateTime.now().format(FMT));
            ps.setString(3, tipo.name());
            ps.setInt(4, total);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("No se generó ID de la transacción");
                txId = keys.getInt(1);
            }
        }
        String insDet = "INSERT INTO detalle_transaccion (transaccion_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insDet)) {
            for (ItemCarrito it : items) {
                ps.setInt(1, txId);
                ps.setInt(2, it.getProducto().getId());
                ps.setInt(3, it.getCantidad());
                ps.setInt(4, it.getProducto().getPrecio());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return txId;
    }

    public List<Transaccion> listarRecientes(int limit) throws SQLException {
        List<Transaccion> result = new ArrayList<>();
        String sql = "SELECT * FROM transaccion ORDER BY fecha DESC LIMIT ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaccion t = new Transaccion();
                    t.setId(rs.getInt("id"));
                    t.setEstudianteId(rs.getInt("estudiante_id"));
                    t.setFecha(LocalDateTime.parse(rs.getString("fecha"), FMT));
                    t.setTipoPago(TipoPago.valueOf(rs.getString("tipo_pago")));
                    t.setTotal(rs.getInt("total"));
                    result.add(t);
                }
            }
        }
        // Cargar detalles
        for (Transaccion t : result) {
            t.setDetalles(listarDetalles(t.getId()));
        }
        return result;
    }

    public List<DetalleTransaccion> listarDetalles(int transaccionId) throws SQLException {
        List<DetalleTransaccion> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nombre AS prod_nombre FROM detalle_transaccion d " +
                     "JOIN producto p ON p.id = d.producto_id WHERE transaccion_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transaccionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleTransaccion d = new DetalleTransaccion();
                    d.setId(rs.getInt("id"));
                    d.setTransaccionId(rs.getInt("transaccion_id"));
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setProductoNombre(rs.getString("prod_nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getInt("precio_unitario"));
                    list.add(d);
                }
            }
        }
        return list;
    }
}
