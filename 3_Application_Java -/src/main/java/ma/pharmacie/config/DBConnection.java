package ma.pharmacie.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = System.getenv().getOrDefault("PHARMACIE_URL",
            "jdbc:mysql://127.0.0.1:3306/pharmacie_db?serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("PHARMACIE_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("PHARMACIE_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Erreur connexion MySQL : " + e.getMessage());
            return false;
        }
    }
}