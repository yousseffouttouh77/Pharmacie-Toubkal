package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT ID_CATEGORIE, NOM_CATEGORIE FROM CATEGORIE ORDER BY NOM_CATEGORIE ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Categorie(rs.getInt("ID_CATEGORIE"), rs.getString("NOM_CATEGORIE")));
            }
        }
        return list;
    }

    public void insert(String nomCategorie) throws SQLException {
        String sql = "INSERT INTO CATEGORIE (NOM_CATEGORIE) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomCategorie.trim());
            ps.executeUpdate();
        }
    }
}