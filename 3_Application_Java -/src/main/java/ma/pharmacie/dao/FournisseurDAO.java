package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.Fournisseur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    public List<Fournisseur> findAll(String search) throws SQLException {
        List<Fournisseur> list = new ArrayList<>();
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT ID_FOURNISSEUR, NOM_FOURNISSEUR, TELEPHONE_FOURNISSEUR, ADRESSE_FOURNISSEUR, MAIL_FOURNISSEUR " +
                     "FROM FOURNISSEUR " +
                     (hasSearch ? "WHERE NOM_FOURNISSEUR LIKE ? OR TELEPHONE_FOURNISSEUR LIKE ? OR MAIL_FOURNISSEUR LIKE ? " : "") +
                     "ORDER BY NOM_FOURNISSEUR ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (hasSearch) {
                String pattern = "%" + search.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Fournisseur(
                            rs.getInt("ID_FOURNISSEUR"),
                            rs.getString("NOM_FOURNISSEUR"),
                            rs.getString("TELEPHONE_FOURNISSEUR"),
                            rs.getString("ADRESSE_FOURNISSEUR"),
                            rs.getString("MAIL_FOURNISSEUR")
                    ));
                }
            }
        }
        return list;
    }

    public void insert(Fournisseur f) throws SQLException {
        String sql = "INSERT INTO FOURNISSEUR (NOM_FOURNISSEUR, TELEPHONE_FOURNISSEUR, ADRESSE_FOURNISSEUR, MAIL_FOURNISSEUR) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur().trim());
            ps.setString(2, f.getTelephoneFournisseur().trim());
            ps.setString(3, f.getAdresseFournisseur().trim());
            ps.setString(4, f.getMailFournisseur().trim());
            ps.executeUpdate();
        }
    }

    public void update(Fournisseur f) throws SQLException {
        String sql = "UPDATE FOURNISSEUR SET NOM_FOURNISSEUR = ?, TELEPHONE_FOURNISSEUR = ?, " +
                     "ADRESSE_FOURNISSEUR = ?, MAIL_FOURNISSEUR = ? WHERE ID_FOURNISSEUR = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur().trim());
            ps.setString(2, f.getTelephoneFournisseur().trim());
            ps.setString(3, f.getAdresseFournisseur().trim());
            ps.setString(4, f.getMailFournisseur().trim());
            ps.setInt(5, f.getIdFournisseur());
            ps.executeUpdate();
        }
    }

    public void delete(int idFournisseur) throws SQLException {
        String sql = "DELETE FROM FOURNISSEUR WHERE ID_FOURNISSEUR = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFournisseur);
            ps.executeUpdate();
        }
    }
}