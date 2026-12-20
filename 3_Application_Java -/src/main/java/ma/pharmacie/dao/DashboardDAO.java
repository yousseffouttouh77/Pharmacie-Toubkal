package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public static class DashboardStats {
        public int totalMedicaments, totalClients, totalFournisseurs;
        public int alertesStockFaible;
        public int totalVentes;
        public double chiffreAffaires;
    }

    public DashboardStats getStats() throws SQLException {
        DashboardStats stats = new DashboardStats();

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            try (PreparedStatement counts = conn.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM CLIENT), (SELECT COUNT(*) FROM FOURNISSEUR)");
                 ResultSet result = counts.executeQuery()) {
                if (result.next()) {
                    stats.totalClients = result.getInt(1);
                    stats.totalFournisseurs = result.getInt(2);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM MEDICAMENT")) {
                if (rs.next()) stats.totalMedicaments = rs.getInt(1);
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM MEDICAMENT WHERE QUANTITE_STOCK < SEUIL_MINIMAL")) {
                if (rs.next()) stats.alertesStockFaible = rs.getInt(1);
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM VENTE")) {
                if (rs.next()) stats.totalVentes = rs.getInt(1);
            }
            try (ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(QUANTITE_VENDUE * PRIX_UNITAIRE_VENTE), 0) FROM CONTENIR")) {
                if (rs.next()) stats.chiffreAffaires = rs.getDouble(1);
            }
        }
        return stats;
    }

    public List<Object[]> getMedicamentsStockFaible() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT m.NOM_MEDICAMENT, c.NOM_CATEGORIE, m.QUANTITE_STOCK, m.SEUIL_MINIMAL, m.DATE_EXPIRATION " +
                     "FROM MEDICAMENT m " +
                     "JOIN CATEGORIE c ON m.ID_CATEGORIE = c.ID_CATEGORIE " +
                     "WHERE m.QUANTITE_STOCK < m.SEUIL_MINIMAL " +
                     "ORDER BY m.QUANTITE_STOCK ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("NOM_MEDICAMENT"),
                        rs.getString("NOM_CATEGORIE"),
                        rs.getInt("QUANTITE_STOCK"),
                        rs.getInt("SEUIL_MINIMAL"),
                        rs.getDate("DATE_EXPIRATION").toString()
                });
            }
        }
        return rows;
    }

    public List<Object[]> getDernieresVentes() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT v.ID_VENTE, v.DATE_VENTE, " +
                     "COALESCE(CONCAT(cl.PRENOM_CLIENT, ' ', cl.NOM_CLIENT), 'Client de passage') AS NOM_COMPLET, " +
                     "v.MODE_PAIEMENT, " +
                     "COALESCE(SUM(co.QUANTITE_VENDUE * co.PRIX_UNITAIRE_VENTE), 0) AS TOTAL " +
                     "FROM VENTE v " +
                     "LEFT JOIN CLIENT cl ON v.ID_CLIENT = cl.ID_CLIENT " +
                     "LEFT JOIN CONTENIR co ON v.ID_VENTE = co.ID_VENTE " +
                     "GROUP BY v.ID_VENTE, v.DATE_VENTE, cl.PRENOM_CLIENT, cl.NOM_CLIENT, v.MODE_PAIEMENT " +
                     "ORDER BY v.DATE_VENTE DESC LIMIT 8";

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("DATE_VENTE");
                rows.add(new Object[]{
                        "#" + rs.getInt("ID_VENTE"),
                        ts != null ? sdf.format(ts) : "-",
                        rs.getString("NOM_COMPLET"),
                        rs.getString("MODE_PAIEMENT"),
                        String.format("%.2f DH", rs.getDouble("TOTAL"))
                });
            }
        }
        return rows;
    }
}