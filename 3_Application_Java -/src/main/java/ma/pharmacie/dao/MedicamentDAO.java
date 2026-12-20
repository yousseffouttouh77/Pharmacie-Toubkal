package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.Medicament;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    public List<Medicament> findAll(String search, boolean stockFaibleSeulement) throws SQLException {
        List<Medicament> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT m.ID_MEDICAMENT, m.ID_CATEGORIE, c.NOM_CATEGORIE, m.NOM_MEDICAMENT, " +
                "m.CODE_BARRE, m.PRIX_UNITAIRE, m.QUANTITE_STOCK, m.SEUIL_MINIMAL, m.DATE_EXPIRATION " +
                "FROM MEDICAMENT m " +
                "JOIN CATEGORIE c ON m.ID_CATEGORIE = c.ID_CATEGORIE WHERE 1=1 "
        );

        boolean hasSearch = search != null && !search.trim().isEmpty();
        boolean exactId = hasSearch && search.trim().matches("#[0-9]+");
        if (exactId) {
            sql.append("AND m.ID_MEDICAMENT = ? ");
        } else if (hasSearch) {
            sql.append("AND (CAST(m.ID_MEDICAMENT AS CHAR) = ? OR m.NOM_MEDICAMENT LIKE ? OR m.CODE_BARRE LIKE ? OR c.NOM_CATEGORIE LIKE ?) ");
        }
        if (stockFaibleSeulement) {
            sql.append("AND m.QUANTITE_STOCK < m.SEUIL_MINIMAL ");
        }
        sql.append("ORDER BY m.NOM_MEDICAMENT ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (exactId) {
                ps.setString(1, search.trim().substring(1));
            } else if (hasSearch) {
                String pattern = "%" + search.trim() + "%";
                ps.setString(1, search.trim());
                ps.setString(4, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date exp = rs.getDate("DATE_EXPIRATION");
                    list.add(new Medicament(
                            rs.getInt("ID_MEDICAMENT"),
                            rs.getInt("ID_CATEGORIE"),
                            rs.getString("NOM_CATEGORIE"),
                            rs.getString("NOM_MEDICAMENT"),
                            rs.getString("CODE_BARRE"),
                            rs.getDouble("PRIX_UNITAIRE"),
                            rs.getInt("QUANTITE_STOCK"),
                            rs.getInt("SEUIL_MINIMAL"),
                            exp != null ? exp.toLocalDate() : null
                    ));
                }
            }
        }
        return list;
    }

    public void insert(Medicament m) throws SQLException {
        String sql = "INSERT INTO MEDICAMENT (ID_CATEGORIE, NOM_MEDICAMENT, CODE_BARRE, PRIX_UNITAIRE, " +
                     "QUANTITE_STOCK, SEUIL_MINIMAL, DATE_EXPIRATION) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdCategorie());
            ps.setString(2, m.getNomMedicament().trim());
            if (m.getCodeBarre() == null || m.getCodeBarre().trim().isEmpty()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, m.getCodeBarre().trim());
            }
            ps.setDouble(4, m.getPrixUnitaire());
            ps.setInt(5, m.getQuantiteStock());
            ps.setInt(6, m.getSeuilMinimal());
            ps.setDate(7, Date.valueOf(m.getDateExpiration()));
            ps.executeUpdate();
        }
    }

    public void update(Medicament m) throws SQLException {
        String sql = "UPDATE MEDICAMENT SET ID_CATEGORIE = ?, NOM_MEDICAMENT = ?, CODE_BARRE = ?, " +
                     "PRIX_UNITAIRE = ?, QUANTITE_STOCK = ?, SEUIL_MINIMAL = ?, DATE_EXPIRATION = ? " +
                     "WHERE ID_MEDICAMENT = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdCategorie());
            ps.setString(2, m.getNomMedicament().trim());
            if (m.getCodeBarre() == null || m.getCodeBarre().trim().isEmpty()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, m.getCodeBarre().trim());
            }
            ps.setDouble(4, m.getPrixUnitaire());
            ps.setInt(5, m.getQuantiteStock());
            ps.setInt(6, m.getSeuilMinimal());
            ps.setDate(7, Date.valueOf(m.getDateExpiration()));
            ps.setInt(8, m.getIdMedicament());
            ps.executeUpdate();
        }
    }

    public void delete(int idMedicament) throws SQLException {
        String sql = "DELETE FROM MEDICAMENT WHERE ID_MEDICAMENT = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMedicament);
            ps.executeUpdate();
        }
    }
}