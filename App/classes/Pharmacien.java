package classes;

import Data.ConnexionBD;
import java.sql.*;

public class Pharmacien {
    private int idPharmacien;
    private String loginPharmacien;
    private String motDePasse;

    public Pharmacien() {
    }

    public Pharmacien(int idPharmacien, String loginPharmacien, String motDePasse) {
        this.idPharmacien = idPharmacien;
        this.loginPharmacien = loginPharmacien;
        this.motDePasse = motDePasse;
    }

    public int getIdPharmacien() {
        return idPharmacien;
    }

    public void setIdPharmacien(int idPharmacien) {
        this.idPharmacien = idPharmacien;
    }

    public String getLoginPharmacien() {
        return loginPharmacien;
    }

    public void setLoginPharmacien(String loginPharmacien) {
        this.loginPharmacien = loginPharmacien;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    /**
     * Vérifie les identifiants du pharmacien dans la base de données (Règle 1).
     * Retourne l'objet Pharmacien si la connexion réussit, sinon null.
     */
    public static Pharmacien authentifier(String login, String motDePasse) throws SQLException {
        String sql = "SELECT ID_PHARMACIEN, LOGIN_PHARMACIEN, MOT_DE_PASSE "
                   + "FROM PHARMACIEN WHERE LOGIN_PHARMACIEN = ? AND MOT_DE_PASSE = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pharmacien(
                        rs.getInt("ID_PHARMACIEN"),
                        rs.getString("LOGIN_PHARMACIEN"),
                        rs.getString("MOT_DE_PASSE")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return loginPharmacien;
    }
}
