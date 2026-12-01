package classes;

import Data.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Client implements Comportement {
    public static final int ID_CLIENT_PASSAGE = 1;

    private int idClient;
    private String nomClient;
    private String prenomClient;
    private String telephoneClient;

    public Client() {
    }

    public Client(int idClient, String nomClient, String prenomClient, String telephoneClient) {
        this.idClient = idClient;
        this.nomClient = nomClient;
        this.prenomClient = prenomClient;
        this.telephoneClient = telephoneClient;
    }

    public Client(String nomClient, String prenomClient, String telephoneClient) {
        this(0, nomClient, prenomClient, telephoneClient);
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public String getPrenomClient() {
        return prenomClient;
    }

    public void setPrenomClient(String prenomClient) {
        this.prenomClient = prenomClient;
    }

    public String getTelephoneClient() {
        return telephoneClient;
    }

    public void setTelephoneClient(String telephoneClient) {
        this.telephoneClient = telephoneClient;
    }

    public boolean estClientDePassage() {
        return idClient == ID_CLIENT_PASSAGE || "Client de passage".equalsIgnoreCase(nomClient);
    }

    @Override
    public boolean ajouter() throws SQLException {
        String sql = "INSERT INTO CLIENT (NOM_CLIENT, PRENOM_CLIENT, TELEPHONE_CLIENT) VALUES (?, ?, ?)";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nomClient);
            ps.setString(2, prenomClient);
            ps.setString(3, telephoneClient);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        this.idClient = keys.getInt(1);
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean modifier() throws SQLException {
        if (estClientDePassage()) {
            throw new SQLException("Le client de passage par défaut ne peut pas être modifié.");
        }
        String sql = "UPDATE CLIENT SET NOM_CLIENT = ?, PRENOM_CLIENT = ?, TELEPHONE_CLIENT = ? WHERE ID_CLIENT = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomClient);
            ps.setString(2, prenomClient);
            ps.setString(3, telephoneClient);
            ps.setInt(4, idClient);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer() throws SQLException {
        if (estClientDePassage()) {
            throw new SQLException("Le client de passage par défaut ne peut pas être supprimé.");
        }
        String sql = "DELETE FROM CLIENT WHERE ID_CLIENT = ?";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            return ps.executeUpdate() > 0;
        }
    }

    private static Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("ID_CLIENT"),
            rs.getString("NOM_CLIENT"),
            rs.getString("PRENOM_CLIENT"),
            rs.getString("TELEPHONE_CLIENT")
        );
    }

    public static List<Client> listerTous() throws SQLException {
        return rechercher("");
    }

    public static List<Client> rechercher(String motCle) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT ID_CLIENT, NOM_CLIENT, PRENOM_CLIENT, TELEPHONE_CLIENT "
                   + "FROM CLIENT WHERE NOM_CLIENT LIKE ? OR PRENOM_CLIENT LIKE ? OR IFNULL(TELEPHONE_CLIENT, '') LIKE ? "
                   + "ORDER BY ID_CLIENT = 1 DESC, NOM_CLIENT, PRENOM_CLIENT";
        Connection con = ConnexionBD.getConnexion();
        String motif = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        }
        return liste;
    }

    public static int compter() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CLIENT";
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
        if (estClientDePassage()) {
            return "Client de passage";
        }
        String tel = (telephoneClient != null && !telephoneClient.isBlank() && !"-".equals(telephoneClient))
                ? " (" + telephoneClient + ")"
                : "";
        return nomClient + " " + prenomClient + tel;
    }
}
