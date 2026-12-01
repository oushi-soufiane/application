package classes;

import Data.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Approvisionnement {
    private int idApprovisionnement;
    private Date dateReception;
    private int idPharmacien;
    private String loginPharmacien;
    private int idFournisseur;
    private String nomFournisseur;
    private int totalBoites;

    public static class LigneAppro {
        private final Medicament medicament;
        private int quantiteRecue;

        public LigneAppro(Medicament medicament, int quantiteRecue) {
            this.medicament = medicament;
            this.quantiteRecue = quantiteRecue;
        }

        public Medicament getMedicament() {
            return medicament;
        }

        public int getQuantiteRecue() {
            return quantiteRecue;
        }

        public void setQuantiteRecue(int quantiteRecue) {
            this.quantiteRecue = quantiteRecue;
        }
    }

    public static class DetailAppro {
        private final int idMedicament;
        private final String nomMedicament;
        private final int quantiteRecue;

        public DetailAppro(int idMedicament, String nomMedicament, int quantiteRecue) {
            this.idMedicament = idMedicament;
            this.nomMedicament = nomMedicament;
            this.quantiteRecue = quantiteRecue;
        }

        public int getIdMedicament() {
            return idMedicament;
        }

        public String getNomMedicament() {
            return nomMedicament;
        }

        public int getQuantiteRecue() {
            return quantiteRecue;
        }
    }

    public Approvisionnement(int idApprovisionnement, Date dateReception, int idPharmacien,
                             String loginPharmacien, int idFournisseur, String nomFournisseur, int totalBoites) {
        this.idApprovisionnement = idApprovisionnement;
        this.dateReception = dateReception;
        this.idPharmacien = idPharmacien;
        this.loginPharmacien = loginPharmacien;
        this.idFournisseur = idFournisseur;
        this.nomFournisseur = nomFournisseur;
        this.totalBoites = totalBoites;
    }

    public int getIdApprovisionnement() {
        return idApprovisionnement;
    }

    public Date getDateReception() {
        return dateReception;
    }

    public int getIdPharmacien() {
        return idPharmacien;
    }

    public String getLoginPharmacien() {
        return loginPharmacien;
    }

    public int getIdFournisseur() {
        return idFournisseur;
    }

    public String getNomFournisseur() {
        return nomFournisseur;
    }

    public int getTotalBoites() {
        return totalBoites;
    }

    /**
     * Enregistre un approvisionnement de manière transactionnelle :
     * - Vérifie que le fournisseur existe (Règle 11)
     * - Insère dans APPROVISIONNEMENT et COMPORTER
     * - Augmente automatiquement QUANTITE_STOCK des médicaments reçus (Règle 12)
     */
    public static int enregistrerApprovisionnement(int idFournisseur, int idPharmacien,
                                                   Date dateReception, List<LigneAppro> lignes) throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un médicament à réceptionner.");
        }
        if (!Fournisseur.existe(idFournisseur)) {
            throw new IllegalStateException("Fournisseur inconnu (Règle 11).");
        }

        Connection con = ConnexionBD.getConnexion();
        boolean oldAutoCommit = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            String sqlInsertAppro = "INSERT INTO APPROVISIONNEMENT (DATE_RECEPTION, ID_PHARMACIEN, ID_FOURNISSEUR) VALUES (?, ?, ?)";
            String sqlInsertComporter = "INSERT INTO COMPORTER (ID_APPROVISIONNEMENT, ID_MEDICAMENT, QUANTITE_RECUE) VALUES (?, ?, ?)";
            String sqlUpdateStock = "UPDATE MEDICAMENT SET QUANTITE_STOCK = QUANTITE_STOCK + ? WHERE ID_MEDICAMENT = ?";

            int idApproGenere = 0;
            try (PreparedStatement psAppro = con.prepareStatement(sqlInsertAppro, Statement.RETURN_GENERATED_KEYS)) {
                psAppro.setDate(1, dateReception);
                psAppro.setInt(2, idPharmacien);
                psAppro.setInt(3, idFournisseur);
                psAppro.executeUpdate();
                try (ResultSet keys = psAppro.getGeneratedKeys()) {
                    if (keys.next()) {
                        idApproGenere = keys.getInt(1);
                    }
                }
            }

            for (LigneAppro ligne : lignes) {
                if (ligne.getQuantiteRecue() <= 0) {
                    throw new IllegalArgumentException("La quantité reçue doit être supérieure à 0.");
                }
                int idMed = ligne.getMedicament().getIdMedicament();

                try (PreparedStatement psComp = con.prepareStatement(sqlInsertComporter)) {
                    psComp.setInt(1, idApproGenere);
                    psComp.setInt(2, idMed);
                    psComp.setInt(3, ligne.getQuantiteRecue());
                    psComp.executeUpdate();
                }

                try (PreparedStatement psStock = con.prepareStatement(sqlUpdateStock)) {
                    psStock.setInt(1, ligne.getQuantiteRecue());
                    psStock.setInt(2, idMed);
                    psStock.executeUpdate();
                }
            }

            con.commit();
            return idApproGenere;
        } catch (Exception ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            if (ex instanceof SQLException) {
                throw (SQLException) ex;
            }
            if (ex instanceof RuntimeException) {
                throw (RuntimeException) ex;
            }
            throw new SQLException(ex.getMessage(), ex);
        } finally {
            try {
                con.setAutoCommit(oldAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }

    public static List<Approvisionnement> listerApprovisionnements() throws SQLException {
        List<Approvisionnement> liste = new ArrayList<>();
        String sql = "SELECT a.ID_APPROVISIONNEMENT, a.DATE_RECEPTION, a.ID_PHARMACIEN, p.LOGIN_PHARMACIEN, "
                   + "a.ID_FOURNISSEUR, f.NOM_FOURNISSEUR, IFNULL(SUM(cp.QUANTITE_RECUE), 0) AS TOTAL_BOITES "
                   + "FROM APPROVISIONNEMENT a "
                   + "JOIN PHARMACIEN p ON a.ID_PHARMACIEN = p.ID_PHARMACIEN "
                   + "JOIN FOURNISSEUR f ON a.ID_FOURNISSEUR = f.ID_FOURNISSEUR "
                   + "LEFT JOIN COMPORTER cp ON a.ID_APPROVISIONNEMENT = cp.ID_APPROVISIONNEMENT "
                   + "GROUP BY a.ID_APPROVISIONNEMENT, a.DATE_RECEPTION, a.ID_PHARMACIEN, p.LOGIN_PHARMACIEN, a.ID_FOURNISSEUR, f.NOM_FOURNISSEUR "
                   + "ORDER BY a.DATE_RECEPTION DESC, a.ID_APPROVISIONNEMENT DESC";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Approvisionnement(
                    rs.getInt("ID_APPROVISIONNEMENT"),
                    rs.getDate("DATE_RECEPTION"),
                    rs.getInt("ID_PHARMACIEN"),
                    rs.getString("LOGIN_PHARMACIEN"),
                    rs.getInt("ID_FOURNISSEUR"),
                    rs.getString("NOM_FOURNISSEUR"),
                    rs.getInt("TOTAL_BOITES")
                ));
            }
        }
        return liste;
    }

    public static List<DetailAppro> listerDetailsApprovisionnement(int idAppro) throws SQLException {
        List<DetailAppro> details = new ArrayList<>();
        String sql = "SELECT cp.ID_MEDICAMENT, m.NOM_MEDICAMENT, cp.QUANTITE_RECUE "
                   + "FROM COMPORTER cp "
                   + "JOIN MEDICAMENT m ON cp.ID_MEDICAMENT = m.ID_MEDICAMENT "
                   + "WHERE cp.ID_APPROVISIONNEMENT = ? "
                   + "ORDER BY m.NOM_MEDICAMENT";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAppro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(new DetailAppro(
                        rs.getInt("ID_MEDICAMENT"),
                        rs.getString("NOM_MEDICAMENT"),
                        rs.getInt("QUANTITE_RECUE")
                    ));
                }
            }
        }
        return details;
    }
}
