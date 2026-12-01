package classes;

import Data.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Fournisseur implements Comportement {
    private int idFournisseur;
    private String nomFournisseur;
    private String telephoneFournisseur;
    private String adresseFournisseur;

    public Fournisseur() {
    }

    public Fournisseur(int idFournisseur, String nomFournisseur, String telephoneFournisseur, String adresseFournisseur) {
        this.idFournisseur = idFournisseur;
        this.nomFournisseur = nomFournisseur;
        this.telephoneFournisseur = telephoneFournisseur;
        this.adresseFournisseur = adresseFournisseur;
    }

    public Fournisseur(String nomFournisseur, String telephoneFournisseur, String adresseFournisseur) {
        this(0, nomFournisseur, telephoneFournisseur, adresseFournisseur);
    }

    public int getIdFournisseur() {
        return idFournisseur;
    }

    public void setIdFournisseur(int idFournisseur) {
        this.idFournisseur = idFournisseur;
    }

    public String getNomFournisseur() {
        return nomFournisseur;
    }

    public void setNomFournisseur(String nomFournisseur) {
        this.nomFournisseur = nomFournisseur;
    }

    public String getTelephoneFournisseur() {
        return telephoneFournisseur;
    }

    public void setTelephoneFournisseur(String telephoneFournisseur) {
        this.telephoneFournisseur = telephoneFournisseur;
    }

    public String getAdresseFournisseur() {
        return adresseFournisseur;
    }

    public void setAdresseFournisseur(String adresseFournisseur) {
        this.adresseFournisseur = adresseFournisseur;
    }

    @Override
    public boolean ajouter() throws SQLException {
        String sql = "INSERT INTO FOURNISSEUR (NOM_FOURNISSEUR, TELEPHONE_FOURNISSEUR, ADRESSE_FOURNISSEUR) VALUES (?, ?, ?)";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nomFournisseur);
            ps.setString(2, telephoneFournisseur);
            ps.setString(3, adresseFournisseur);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        this.idFournisseur = keys.getInt(1);
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean modifier() throws SQLException {
        String sql = "UPDATE FOURNISSEUR SET NOM_FOURNISSEUR = ?, TELEPHONE_FOURNISSEUR = ?, ADRESSE_FOURNISSEUR = ? WHERE ID_FOURNISSEUR = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomFournisseur);
            ps.setString(2, telephoneFournisseur);
            ps.setString(3, adresseFournisseur);
            ps.setInt(4, idFournisseur);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer() throws SQLException {
        String sql = "DELETE FROM FOURNISSEUR WHERE ID_FOURNISSEUR = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFournisseur);
            return ps.executeUpdate() > 0;
        }
    }

    private static Fournisseur mapRow(ResultSet rs) throws SQLException {
        return new Fournisseur(
            rs.getInt("ID_FOURNISSEUR"),
            rs.getString("NOM_FOURNISSEUR"),
            rs.getString("TELEPHONE_FOURNISSEUR"),
            rs.getString("ADRESSE_FOURNISSEUR")
        );
    }

    public static List<Fournisseur> listerTous() throws SQLException {
        return rechercher("");
    }

    public static List<Fournisseur> rechercher(String motCle) throws SQLException {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT ID_FOURNISSEUR, NOM_FOURNISSEUR, TELEPHONE_FOURNISSEUR, ADRESSE_FOURNISSEUR "
                   + "FROM FOURNISSEUR WHERE NOM_FOURNISSEUR LIKE ? OR IFNULL(ADRESSE_FOURNISSEUR, '') LIKE ? "
                   + "ORDER BY NOM_FOURNISSEUR";
        Connection con = ConnexionBD.getConnexion();
        String motif = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        }
        return liste;
    }

    public static boolean existe(int idFournisseur) throws SQLException {
        String sql = "SELECT 1 FROM FOURNISSEUR WHERE ID_FOURNISSEUR = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFournisseur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static int compter() throws SQLException {
        String sql = "SELECT COUNT(*) FROM FOURNISSEUR";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return nomFournisseur;
    }
}
