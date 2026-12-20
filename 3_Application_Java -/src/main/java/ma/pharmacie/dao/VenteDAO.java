package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.LigneVente;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    public int enregistrerVente(int idUtilisateur, Integer idClient, String modePaiement, List<LigneVente> lignes)
            throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            throw new SQLException("Le panier de vente est vide.");
        }

        String checkStockSql = "SELECT NOM_MEDICAMENT, QUANTITE_STOCK FROM MEDICAMENT WHERE ID_MEDICAMENT = ? FOR UPDATE";
        String insertVenteSql = "INSERT INTO VENTE (ID_UTILISATEUR, ID_CLIENT, MODE_PAIEMENT) VALUES (?, ?, ?)";
        String insertContenirSql = "INSERT INTO CONTENIR (ID_VENTE, ID_MEDICAMENT, QUANTITE_VENDUE, PRIX_UNITAIRE_VENTE) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE MEDICAMENT SET QUANTITE_STOCK = QUANTITE_STOCK - ? WHERE ID_MEDICAMENT = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Vérifier le stock disponible en base pour chaque médicament
                try (PreparedStatement psCheck = conn.prepareStatement(checkStockSql)) {
                    for (LigneVente l : lignes) {
                        psCheck.setInt(1, l.getIdMedicament());
                        try (ResultSet rs = psCheck.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Médicament introuvable : " + l.getNomMedicament());
                            }
                            int stockDispo = rs.getInt("QUANTITE_STOCK");
                            if (stockDispo < l.getQuantite()) {
                                throw new SQLException("Stock insuffisant pour " + rs.getString("NOM_MEDICAMENT")
                                        + " (disponible : " + stockDispo + ", demandé : " + l.getQuantite() + ").");
                            }
                        }
                    }
                }

                // 2. Insérer la vente
                int idVente;
                try (PreparedStatement psVente = conn.prepareStatement(insertVenteSql, Statement.RETURN_GENERATED_KEYS)) {
                    psVente.setInt(1, idUtilisateur);
                    if (idClient == null || idClient <= 0) {
                        psVente.setNull(2, Types.INTEGER);
                    } else {
                        psVente.setInt(2, idClient);
                    }
                    psVente.setString(3, modePaiement);
                    psVente.executeUpdate();

                    try (ResultSet keys = psVente.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Impossible de récupérer l'identifiant de la vente.");
                        }
                        idVente = keys.getInt(1);
                    }
                }

                // 3. Insérer les lignes dans CONTENIR et diminuer le stock
                try (PreparedStatement psContenir = conn.prepareStatement(insertContenirSql);
                     PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                    for (LigneVente l : lignes) {
                        psContenir.setInt(1, idVente);
                        psContenir.setInt(2, l.getIdMedicament());
                        psContenir.setInt(3, l.getQuantite());
                        psContenir.setDouble(4, l.getPrixUnitaire());
                        psContenir.executeUpdate();

                        psStock.setInt(1, l.getQuantite());
                        psStock.setInt(2, l.getIdMedicament());
                        psStock.executeUpdate();
                    }
                }

                conn.commit();
                return idVente;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public record Detail(String nom, int quantite, java.math.BigDecimal prix) {
        public java.math.BigDecimal montant() {
            return prix.multiply(java.math.BigDecimal.valueOf(quantite));
        }
    }

    public List<Detail> getDetails(int idVente) throws SQLException {
        String sql = "SELECT m.NOM_MEDICAMENT, c.QUANTITE_VENDUE, c.PRIX_UNITAIRE_VENTE " +
                "FROM CONTENIR c JOIN MEDICAMENT m ON c.ID_MEDICAMENT = m.ID_MEDICAMENT " +
                "WHERE c.ID_VENTE = ? ORDER BY m.NOM_MEDICAMENT";
        List<Detail> details = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) details.add(new Detail(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)));
            }
        }
        return details;
    }

    public List<Object[]> getHistoriqueVentes() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT v.ID_VENTE, v.DATE_VENTE, " +
                     "COALESCE(CONCAT(c.PRENOM_CLIENT, ' ', c.NOM_CLIENT), 'Client de passage') AS CLIENT_NOM, " +
                     "CONCAT(u.PRENOM_UTILISATEUR, ' ', u.NOM_UTILISATEUR) AS CAISSIER, " +
                     "v.MODE_PAIEMENT, " +
                     "COALESCE(SUM(co.QUANTITE_VENDUE), 0) AS NB_ARTICLES, " +
                     "COALESCE(SUM(co.QUANTITE_VENDUE * co.PRIX_UNITAIRE_VENTE), 0) AS TOTAL " +
                     "FROM VENTE v " +
                     "JOIN UTILISATEUR u ON v.ID_UTILISATEUR = u.ID_UTILISATEUR " +
                     "LEFT JOIN CLIENT c ON v.ID_CLIENT = c.ID_CLIENT " +
                     "LEFT JOIN CONTENIR co ON v.ID_VENTE = co.ID_VENTE " +
                     "GROUP BY v.ID_VENTE, v.DATE_VENTE, c.PRENOM_CLIENT, c.NOM_CLIENT, " +
                     "u.PRENOM_UTILISATEUR, u.NOM_UTILISATEUR, v.MODE_PAIEMENT " +
                     "ORDER BY v.DATE_VENTE DESC";

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("DATE_VENTE");
                rows.add(new Object[]{
                        "#" + rs.getInt("ID_VENTE"),
                        ts != null ? sdf.format(ts) : "-",
                        rs.getString("CLIENT_NOM"),
                        rs.getString("CAISSIER"),
                        rs.getString("MODE_PAIEMENT"),
                        rs.getInt("NB_ARTICLES"),
                        String.format("%.2f DH", rs.getDouble("TOTAL"))
                });
            }
        }
        return rows;
    }
}