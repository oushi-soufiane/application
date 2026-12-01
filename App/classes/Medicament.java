package classes;

import Data.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Medicament implements Comportement {
    private int idMedicament;
    private String nomMedicament;
    private double prix;
    private int quantiteStock;
    private int seuilMinimal;

    public Medicament() {
    }

    public Medicament(int idMedicament, String nomMedicament, double prix, int quantiteStock, int seuilMinimal) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
        this.seuilMinimal = seuilMinimal;
    }

    public Medicament(String nomMedicament, double prix, int quantiteStock, int seuilMinimal) {
        this(0, nomMedicament, prix, quantiteStock, seuilMinimal);
    }

    public int getIdMedicament() {
        return idMedicament;
    }

    public void setIdMedicament(int idMedicament) {
        this.idMedicament = idMedicament;
    }

    public String getNomMedicament() {
        return nomMedicament;
    }

    public void setNomMedicament(String nomMedicament) {
        this.nomMedicament = nomMedicament;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public int getSeuilMinimal() {
        return seuilMinimal;
    }

    public void setSeuilMinimal(int seuilMinimal) {
        this.seuilMinimal = seuilMinimal;
    }

    /**
     * Donnée calculée : true si la quantité en stock est inférieure ou égale au seuil minimal (Règle 13).
     */
    public boolean estStockFaible() {
        return quantiteStock <= seuilMinimal;
    }

    /**
     * Donnée calculée etat_stock : "faible" ou "normal".
     */
    public String getEtatStock() {
        return estStockFaible() ? "faible" : "normal";
    }

    @Override
    public boolean ajouter() throws SQLException {
        String sql = "INSERT INTO MEDICAMENT (NOM_MEDICAMENT, PRIX, QUANTITE_STOCK, SEUIL_MINIMAL) VALUES (?, ?, ?, ?)";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nomMedicament);
            ps.setDouble(2, prix);
            ps.setInt(3, quantiteStock);
            ps.setInt(4, seuilMinimal);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        this.idMedicament = keys.getInt(1);
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean modifier() throws SQLException {
        String sql = "UPDATE MEDICAMENT SET NOM_MEDICAMENT = ?, PRIX = ?, QUANTITE_STOCK = ?, SEUIL_MINIMAL = ? WHERE ID_MEDICAMENT = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomMedicament);
            ps.setDouble(2, prix);
            ps.setInt(3, quantiteStock);
            ps.setInt(4, seuilMinimal);
            ps.setInt(5, idMedicament);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer() throws SQLException {
        String sql = "DELETE FROM MEDICAMENT WHERE ID_MEDICAMENT = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMedicament);
            return ps.executeUpdate() > 0;
        }
    }

    private static Medicament mapRow(ResultSet rs) throws SQLException {
        return new Medicament(
            rs.getInt("ID_MEDICAMENT"),
            rs.getString("NOM_MEDICAMENT"),
            rs.getDouble("PRIX"),
            rs.getInt("QUANTITE_STOCK"),
            rs.getInt("SEUIL_MINIMAL")
        );
    }

    public static List<Medicament> listerTous() throws SQLException {
        return rechercher("");
    }

    public static List<Medicament> rechercher(String motCle) throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT ID_MEDICAMENT, NOM_MEDICAMENT, PRIX, QUANTITE_STOCK, SEUIL_MINIMAL "
                   + "FROM MEDICAMENT WHERE NOM_MEDICAMENT LIKE ? ORDER BY NOM_MEDICAMENT";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + (motCle == null ? "" : motCle.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        }
        return liste;
    }

    public static List<Medicament> listerStockFaible() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT ID_MEDICAMENT, NOM_MEDICAMENT, PRIX, QUANTITE_STOCK, SEUIL_MINIMAL "
                   + "FROM MEDICAMENT WHERE QUANTITE_STOCK <= SEUIL_MINIMAL ORDER BY QUANTITE_STOCK ASC, NOM_MEDICAMENT";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapRow(rs));
            }
        }
        return liste;
    }

    public static Medicament trouverParId(int id) throws SQLException {
        String sql = "SELECT ID_MEDICAMENT, NOM_MEDICAMENT, PRIX, QUANTITE_STOCK, SEUIL_MINIMAL "
                   + "FROM MEDICAMENT WHERE ID_MEDICAMENT = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static int compter() throws SQLException {
        String sql = "SELECT COUNT(*) FROM MEDICAMENT";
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
        return String.format("%s (%.2f DH | Stock: %d)", nomMedicament, prix, quantiteStock);
    }
}
