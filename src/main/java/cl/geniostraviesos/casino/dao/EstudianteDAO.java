package cl.geniostraviesos.casino.dao;

import cl.geniostraviesos.casino.db.Database;
import cl.geniostraviesos.casino.model.Estudiante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EstudianteDAO {

    public Estudiante buscarPorQr(String qrToken) throws SQLException {
        String sql = "SELECT * FROM estudiante WHERE qr_token = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, qrToken);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
                return null;
            }
        }
    }

    public Estudiante buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM estudiante WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
                return null;
            }
        }
    }

    public List<Estudiante> listarTodos() throws SQLException {
        List<Estudiante> lista = new ArrayList<>();
        String sql = "SELECT * FROM estudiante ORDER BY apellido, nombre";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public void actualizarSaldos(int estudianteId, int saldoGeneral, int saldoAlmuerzos)
            throws SQLException {
        String sql = "UPDATE estudiante SET saldo_general = ?, saldo_almuerzos = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, saldoGeneral);
            ps.setInt(2, saldoAlmuerzos);
            ps.setInt(3, estudianteId);
            ps.executeUpdate();
        }
    }

    private Estudiante mapear(ResultSet rs) throws SQLException {
        return new Estudiante(
                rs.getInt("id"),
                rs.getString("rut"),
                rs.getString("qr_token"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("curso"),
                rs.getInt("saldo_general"),
                rs.getInt("saldo_almuerzos"),
                rs.getInt("activo") == 1
        );
    }
}
