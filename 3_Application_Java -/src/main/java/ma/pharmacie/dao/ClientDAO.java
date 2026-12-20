package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> findAll(String search) throws SQLException {
        List<Client> list = new ArrayList<>();
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT ID_CLIENT, NOM_CLIENT, PRENOM_CLIENT, TELEPHONE_CLIENT, ADRESSE_CLIENT, DATE_INSCRIPTION " +
                     "FROM CLIENT " +
                     (hasSearch ? "WHERE NOM_CLIENT LIKE ? OR PRENOM_CLIENT LIKE ? OR TELEPHONE_CLIENT LIKE ? " : "") +
                     "ORDER BY NOM_CLIENT ASC, PRENOM_CLIENT ASC";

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
                    Date d = rs.getDate("DATE_INSCRIPTION");
                    list.add(new Client(
                            rs.getInt("ID_CLIENT"),
                            rs.getString("NOM_CLIENT"),
                            rs.getString("PRENOM_CLIENT"),
                            rs.getString("TELEPHONE_CLIENT"),
                            rs.getString("ADRESSE_CLIENT"),
                            d != null ? d.toLocalDate() : null
                    ));
                }
            }
        }
        return list;
    }

    public void insert(Client c) throws SQLException {
        String sql = "INSERT INTO CLIENT (NOM_CLIENT, PRENOM_CLIENT, TELEPHONE_CLIENT, ADRESSE_CLIENT) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient().trim());
            ps.setString(2, c.getPrenomClient().trim());
            ps.setString(3, c.getTelephoneClient().trim());
            ps.setString(4, c.getAdresseClient().trim());
            ps.executeUpdate();
        }
    }

    public void update(Client c) throws SQLException {
        String sql = "UPDATE CLIENT SET NOM_CLIENT = ?, PRENOM_CLIENT = ?, TELEPHONE_CLIENT = ?, ADRESSE_CLIENT = ? " +
                     "WHERE ID_CLIENT = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient().trim());
            ps.setString(2, c.getPrenomClient().trim());
            ps.setString(3, c.getTelephoneClient().trim());
            ps.setString(4, c.getAdresseClient().trim());
            ps.setInt(5, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void delete(int idClient) throws SQLException {
        String sql = "DELETE FROM CLIENT WHERE ID_CLIENT = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ps.executeUpdate();
        }
    }
}