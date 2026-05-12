package cl.geniostraviesos.casino.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso centralizado a la base de datos SQLite embebida.
 * Crea el archivo casino.db en el directorio actual si no existe.
 */
public final class Database {

    private static final String DB_URL = "jdbc:sqlite:casino.db";

    private Database() {}

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(DB_URL);
        // SQLite requiere habilitar las foreign keys por conexión
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return c;
    }

    /**
     * Inicializa la base: crea las tablas y carga datos demo si está vacía.
     */
    public static void inicializar() {
        try (Connection conn = getConnection()) {
            ejecutarScript(conn, "/schema.sql");

            // Si no hay estudiantes, cargar datos demo
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) AS n FROM estudiante")) {
                if (rs.next() && rs.getInt("n") == 0) {
                    ejecutarScript(conn, "/seed.sql");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar la base de datos", e);
        }
    }

    private static void ejecutarScript(Connection conn, String resourcePath) throws Exception {
        InputStream in = Database.class.getResourceAsStream(resourcePath);
        if (in == null) {
            throw new IllegalStateException("No se encontró el recurso: " + resourcePath);
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
                sb.append(line).append('\n');
            }
        }
        String script = sb.toString();
        try (Statement st = conn.createStatement()) {
            for (String sentencia : script.split(";")) {
                String s = sentencia.trim();
                if (!s.isEmpty()) {
                    st.execute(s);
                }
            }
        }
    }
}
