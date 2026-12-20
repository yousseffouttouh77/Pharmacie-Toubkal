package ma.pharmacie.dao;

import ma.pharmacie.config.DBConnection;
import ma.pharmacie.model.Utilisateur;

import java.sql.*;

public class UtilisateurDAO {

    public Utilisateur authentifier(String login, String motDePasse) throws SQLException {
        String sql = "SELECT ID_UTILISATEUR, NOM_UTILISATEUR, PRENOM_UTILISATEUR, LOGIN, " +
                     "MOT_DE_PASSE, ROLE, DATE_CREATION_COMPTE, ETAT_COMPTE " +
                     "FROM UTILISATEUR " +
                     "WHERE LOGIN = ? AND MOT_DE_PASSE = ? AND ETAT_COMPTE = 'Actif'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login.trim());
            ps.setString(2, motDePasse);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("DATE_CREATION_COMPTE");
                    return new Utilisateur(
                            rs.getInt("ID_UTILISATEUR"),
                            rs.getString("NOM_UTILISATEUR"),
                            rs.getString("PRENOM_UTILISATEUR"),
                            rs.getString("LOGIN"),
                            rs.getString("MOT_DE_PASSE"),
                            rs.getString("ROLE"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("ETAT_COMPTE")
                    );
                }
            }
        }
        return null;
    }
}