package cl.geniostraviesos.casino.service;

import cl.geniostraviesos.casino.dao.EstudianteDAO;
import cl.geniostraviesos.casino.dao.ProductoDAO;
import cl.geniostraviesos.casino.dao.TransaccionDAO;
import cl.geniostraviesos.casino.db.Database;
import cl.geniostraviesos.casino.model.Estudiante;
import cl.geniostraviesos.casino.model.ItemCarrito;
import cl.geniostraviesos.casino.model.TipoPago;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Orquesta la venta dentro del casino aplicando las reglas del caso:
 *  - El saldo prepagado de almuerzos SOLO puede usarse para productos categoría ALMUERZO.
 *  - El saldo general (dinero) puede usarse para cualquier producto.
 *  - El estudiante debe estar activo.
 *  - No se permite saldo negativo.
 *  - Todo el proceso se ejecuta dentro de una transacción JDBC.
 */
public class VentaService {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final TransaccionDAO transaccionDAO = new TransaccionDAO();

    public ResultadoVenta vender(int estudianteId, List<ItemCarrito> items, TipoPago tipoPago) {
        if (items == null || items.isEmpty()) {
            return ResultadoVenta.error("El carrito está vacío.");
        }

        Connection conn = null;
        try {
            Estudiante est = estudianteDAO.buscarPorId(estudianteId);
            if (est == null) {
                return ResultadoVenta.error("Estudiante no encontrado.");
            }
            if (!est.isActivo()) {
                return ResultadoVenta.error("La tarjeta del estudiante está inactiva o bloqueada.");
            }

            // Validaciones según tipo de pago
            if (tipoPago == TipoPago.PREPAGO_ALMUERZO) {
                int totalAlmuerzos = 0;
                for (ItemCarrito it : items) {
                    if (!it.getProducto().esAlmuerzo()) {
                        return ResultadoVenta.error(
                                "Los almuerzos prepagados sólo son canjeables por almuerzos. " +
                                "El producto \"" + it.getProducto().getNombre() + "\" no califica.");
                    }
                    totalAlmuerzos += it.getCantidad();
                }
                if (totalAlmuerzos > est.getSaldoAlmuerzos()) {
                    return ResultadoVenta.error(
                            "Saldo de almuerzos prepagados insuficiente. " +
                            "Disponible: " + est.getSaldoAlmuerzos() +
                            ", requerido: " + totalAlmuerzos + ".");
                }
            }

            int total = 0;
            for (ItemCarrito it : items) {
                total += it.getSubtotal();
            }

            if (tipoPago == TipoPago.SALDO && total > est.getSaldoGeneral()) {
                return ResultadoVenta.error(
                        "Saldo insuficiente. Saldo actual: $" + est.getSaldoGeneral() +
                        ", total venta: $" + total + ".");
            }

            // Persistencia transaccional
            conn = Database.getConnection();
            conn.setAutoCommit(false);

            int txId = transaccionDAO.insertar(conn, est.getId(), tipoPago, total, items);
            for (ItemCarrito it : items) {
                productoDAO.descontarStock(it.getProducto().getId(), it.getCantidad());
            }

            int nuevoSaldoGen = est.getSaldoGeneral();
            int nuevoSaldoAlm = est.getSaldoAlmuerzos();
            if (tipoPago == TipoPago.SALDO) {
                nuevoSaldoGen -= total;
            } else { // PREPAGO_ALMUERZO
                int unidades = 0;
                for (ItemCarrito it : items) unidades += it.getCantidad();
                nuevoSaldoAlm -= unidades;
            }
            estudianteDAO.actualizarSaldos(est.getId(), nuevoSaldoGen, nuevoSaldoAlm);

            conn.commit();

            return new ResultadoVenta(true, "Venta procesada correctamente.",
                    txId, total, nuevoSaldoGen, nuevoSaldoAlm);

        } catch (SQLException ex) {
            rollback(conn);
            return ResultadoVenta.error("Error al procesar la venta: " + ex.getMessage());
        } finally {
            close(conn);
        }
    }

    private void rollback(Connection c) {
        if (c == null) return;
        try { c.rollback(); } catch (SQLException ignore) { }
    }

    private void close(Connection c) {
        if (c == null) return;
        try { c.setAutoCommit(true); c.close(); } catch (SQLException ignore) { }
    }
}
