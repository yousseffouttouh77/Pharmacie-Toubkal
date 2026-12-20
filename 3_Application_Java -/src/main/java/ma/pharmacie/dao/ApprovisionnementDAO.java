package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.LigneApprovisionnement;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class ApprovisionnementDAO {

    public int enregistrerApprovisionnement(int idUtilisateur, int idFournisseur, String referenceFacture,
                                            List<LigneApprovisionnement> lignes) throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            throw new SQLException("Aucun médicament dans l'approvisionnement.");
        }

        String insertApproSql = "INSERT INTO APPROVISIONNEMENT (ID_UTILISATEUR, ID_FOURNISSEUR, REFERENCE_FACTURE) VALUES (?, ?, ?)";
        String insertLigneSql = "INSERT INTO APPROVISIONNER (ID_APPROVISIONNEMENT, ID_MEDICAMENT, PRIX_ACHAT_UNITAIRE, QUANTITE_RECUE) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE MEDICAMENT SET QUANTITE_STOCK = QUANTITE_STOCK + ? WHERE ID_MEDICAMENT = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idAppro;
                try (PreparedStatement psAppro = conn.prepareStatement(insertApproSql, Statement.RETURN_GENERATED_KEYS)) {
                    psAppro.setInt(1, idUtilisateur);
                    psAppro.setInt(2, idFournisseur);
                    psAppro.setString(3, referenceFacture.trim());
                    psAppro.executeUpdate();

                    try (ResultSet keys = psAppro.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Impossible de récupérer l'identifiant de l'approvisionnement.");
                        }
                        idAppro = keys.getInt(1);
                    }
                }

                try (PreparedStatement psLigne = conn.prepareStatement(insertLigneSql);
                     PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                    for (LigneApprovisionnement l : lignes) {
                        psLigne.setInt(1, idAppro);
                        psLigne.setInt(2, l.getIdMedicament());
                        psLigne.setDouble(3, l.getPrixAchatUnitaire());
                        psLigne.setInt(4, l.getQuantiteRecue());
                        psLigne.executeUpdate();

                        psStock.setInt(1, l.getQuantiteRecue());
                        psStock.setInt(2, l.getIdMedicament());
                        psStock.executeUpdate();
                    }
                }

                conn.commit();
                return idAppro;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Object[]> getHistoriqueApprovisionnements() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT a.ID_APPROVISIONNEMENT, a.REFERENCE_FACTURE, a.DATE_APPROVISIONNEMENT, " +
                     "f.NOM_FOURNISSEUR, " +
                     "CONCAT(u.PRENOM_UTILISATEUR, ' ', u.NOM_UTILISATEUR) AS UTILISATEUR_NOM, " +
                     "COALESCE(SUM(ap.QUANTITE_RECUE), 0) AS TOTAL_QTE, " +
                     "COALESCE(SUM(ap.QUANTITE_RECUE * ap.PRIX_ACHAT_UNITAIRE), 0) AS TOTAL_ACHAT " +
                     "FROM APPROVISIONNEMENT a " +
                     "JOIN FOURNISSEUR f ON a.ID_FOURNISSEUR = f.ID_FOURNISSEUR " +
                     "JOIN UTILISATEUR u ON a.ID_UTILISATEUR = u.ID_UTILISATEUR " +
                     "LEFT JOIN APPROVISIONNER ap ON a.ID_APPROVISIONNEMENT = ap.ID_APPROVISIONNEMENT " +
                     "GROUP BY a.ID_APPROVISIONNEMENT, a.REFERENCE_FACTURE, a.DATE_APPROVISIONNEMENT, " +
                     "f.NOM_FOURNISSEUR, u.PRENOM_UTILISATEUR, u.NOM_UTILISATEUR " +
                     "ORDER BY a.DATE_APPROVISIONNEMENT DESC";

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("DATE_APPROVISIONNEMENT");
                rows.add(new Object[]{
                        "#" + rs.getInt("ID_APPROVISIONNEMENT"),
                        rs.getString("REFERENCE_FACTURE"),
                        ts != null ? sdf.format(ts) : "-",
                        rs.getString("NOM_FOURNISSEUR"),
                        rs.getString("UTILISATEUR_NOM"),
                        rs.getInt("TOTAL_QTE"),
                        String.format("%.2f DH", rs.getDouble("TOTAL_ACHAT"))
                });
            }
        }
        return rows;
    }
}