package classes;

import Data.ConnexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Vente {
    private int idVente;
    private Timestamp dateVente;
    private int idClient;
    private String nomClient;
    private int idPharmacien;
    private String loginPharmacien;
    private double montantTotal;

    public static class DetailVente {
        private final int idMedicament;
        private final String nomMedicament;
        private final int quantiteVendue;
        private final double prixUnitaire;

        public DetailVente(int idMedicament, String nomMedicament, int quantiteVendue, double prixUnitaire) {
            this.idMedicament = idMedicament;
            this.nomMedicament = nomMedicament;
            this.quantiteVendue = quantiteVendue;
            this.prixUnitaire = prixUnitaire;
        }

        public int getIdMedicament() {
            return idMedicament;
        }

        public String getNomMedicament() {
            return nomMedicament;
        }

        public int getQuantiteVendue() {
            return quantiteVendue;
        }

        public double getPrixUnitaire() {
            return prixUnitaire;
        }

        public double getSousTotal() {
            return quantiteVendue * prixUnitaire;
        }
    }

    public static class ResultatVente {
        private final int idVente;
        private final double montantTotal;
        private final List<Medicament> alertesStockFaible;

        public ResultatVente(int idVente, double montantTotal, List<Medicament> alertesStockFaible) {
            this.idVente = idVente;
            this.montantTotal = montantTotal;
            this.alertesStockFaible = alertesStockFaible;
        }

        public int getIdVente() {
            return idVente;
        }

        public double getMontantTotal() {
            return montantTotal;
        }

        public List<Medicament> getAlertesStockFaible() {
            return alertesStockFaible;
        }
    }

    public Vente(int idVente, Timestamp dateVente, int idClient, String nomClient,
                 int idPharmacien, String loginPharmacien, double montantTotal) {
        this.idVente = idVente;
        this.dateVente = dateVente;
        this.idClient = idClient;
        this.nomClient = nomClient;
        this.idPharmacien = idPharmacien;
        this.loginPharmacien = loginPharmacien;
        this.montantTotal = montantTotal;
    }

    public int getIdVente() {
        return idVente;
    }

    public Timestamp getDateVente() {
        return dateVente;
    }

    public int getIdClient() {
        return idClient;
    }

    public String getNomClient() {
        return nomClient;
    }

    public int getIdPharmacien() {
        return idPharmacien;
    }

    public String getLoginPharmacien() {
        return loginPharmacien;
    }

    public double getMontantTotal() {
        return montantTotal;
    }

    /**
     * Valide et enregistre une vente complète de manière transactionnelle :
     * - Vérifie que le panier n'est pas vide (Règle 6)
     * - Vérifie le stock en base pour chaque médicament (Règle 7)
     * - Enregistre VENTE et CONTENIR avec prix_unitaire (Règle 8 & 9)
     * - Décrémente automatiquement le stock (Règle 10)
     * - Détecte les médicaments passant sous le seuil minimal (Règle 13)
     */
    public static ResultatVente enregistrerVente(int idClient, int idPharmacien, Panier panier) throws SQLException {
        if (panier == null || panier.estVide()) {
            throw new IllegalArgumentException("Le panier est vide : ajoutez au moins un médicament.");
        }

        Connection con = ConnexionBD.getConnexion();
        boolean oldAutoCommit = con.getAutoCommit();
        List<Medicament> alertes = new ArrayList<>();

        try {
            con.setAutoCommit(false);

            String sqlVerifStock = "SELECT NOM_MEDICAMENT, PRIX, QUANTITE_STOCK, SEUIL_MINIMAL "
                                 + "FROM MEDICAMENT WHERE ID_MEDICAMENT = ? FOR UPDATE";
            String sqlInsertVente = "INSERT INTO VENTE (DATE_VENTE, ID_CLIENT, ID_PHARMACIEN) VALUES (NOW(), ?, ?)";
            String sqlInsertContenir = "INSERT INTO CONTENIR (ID_VENTE, ID_MEDICAMENT, QUANTITE_VENDUE, PRIX_UNITAIRE) VALUES (?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE MEDICAMENT SET QUANTITE_STOCK = QUANTITE_STOCK - ? WHERE ID_MEDICAMENT = ?";

            int idVenteGenere = 0;
            try (PreparedStatement psVente = con.prepareStatement(sqlInsertVente, Statement.RETURN_GENERATED_KEYS)) {
                psVente.setInt(1, idClient);
                psVente.setInt(2, idPharmacien);
                psVente.executeUpdate();
                try (ResultSet keys = psVente.getGeneratedKeys()) {
                    if (keys.next()) {
                        idVenteGenere = keys.getInt(1);
                    }
                }
            }

            double total = 0;
            for (Panier.LignePanier ligne : panier.getLignes()) {
                int idMed = ligne.getMedicament().getIdMedicament();
                int qteDemandee = ligne.getQuantite();

                String nomMed;
                double prixActuel;
                int stockDispo;
                int seuil;

                try (PreparedStatement psVerif = con.prepareStatement(sqlVerifStock)) {
                    psVerif.setInt(1, idMed);
                    try (ResultSet rs = psVerif.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Médicament introuvable (ID " + idMed + ").");
                        }
                        nomMed = rs.getString("NOM_MEDICAMENT");
                        prixActuel = rs.getDouble("PRIX");
                        stockDispo = rs.getInt("QUANTITE_STOCK");
                        seuil = rs.getInt("SEUIL_MINIMAL");
                    }
                }

                if (qteDemandee > stockDispo) {
                    throw new IllegalStateException(
                        String.format("Stock insuffisant pour %s (disponible : %d, demandé : %d).",
                            nomMed, stockDispo, qteDemandee)
                    );
                }

                try (PreparedStatement psContenir = con.prepareStatement(sqlInsertContenir)) {
                    psContenir.setInt(1, idVenteGenere);
                    psContenir.setInt(2, idMed);
                    psContenir.setInt(3, qteDemandee);
                    psContenir.setDouble(4, prixActuel);
                    psContenir.executeUpdate();
                }

                try (PreparedStatement psStock = con.prepareStatement(sqlUpdateStock)) {
                    psStock.setInt(1, qteDemandee);
                    psStock.setInt(2, idMed);
                    psStock.executeUpdate();
                }

                int nouveauStock = stockDispo - qteDemandee;
                if (nouveauStock <= seuil) {
                    alertes.add(new Medicament(idMed, nomMed, prixActuel, nouveauStock, seuil));
                }
                total += qteDemandee * prixActuel;
            }

            con.commit();
            return new ResultatVente(idVenteGenere, total, alertes);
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

    public static List<Vente> listerVentes() throws SQLException {
        List<Vente> liste = new ArrayList<>();
        String sql = "SELECT v.ID_VENTE, v.DATE_VENTE, v.ID_CLIENT, "
                   + "CASE WHEN c.ID_CLIENT = 1 OR c.NOM_CLIENT = 'Client de passage' THEN 'Client de passage' "
                   + "ELSE CONCAT(c.NOM_CLIENT, ' ', c.PRENOM_CLIENT) END AS NOM_COMPLET, "
                   + "v.ID_PHARMACIEN, p.LOGIN_PHARMACIEN, "
                   + "IFNULL(SUM(ct.QUANTITE_VENDUE * ct.PRIX_UNITAIRE), 0) AS MONTANT_TOTAL "
                   + "FROM VENTE v "
                   + "JOIN CLIENT c ON v.ID_CLIENT = c.ID_CLIENT "
                   + "JOIN PHARMACIEN p ON v.ID_PHARMACIEN = p.ID_PHARMACIEN "
                   + "LEFT JOIN CONTENIR ct ON v.ID_VENTE = ct.ID_VENTE "
                   + "GROUP BY v.ID_VENTE, v.DATE_VENTE, v.ID_CLIENT, NOM_COMPLET, v.ID_PHARMACIEN, p.LOGIN_PHARMACIEN "
                   + "ORDER BY v.DATE_VENTE DESC, v.ID_VENTE DESC";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Vente(
                    rs.getInt("ID_VENTE"),
                    rs.getTimestamp("DATE_VENTE"),
                    rs.getInt("ID_CLIENT"),
                    rs.getString("NOM_COMPLET"),
                    rs.getInt("ID_PHARMACIEN"),
                    rs.getString("LOGIN_PHARMACIEN"),
                    rs.getDouble("MONTANT_TOTAL")
                ));
            }
        }
        return liste;
    }

    public static List<DetailVente> listerDetailsVente(int idVente) throws SQLException {
        List<DetailVente> details = new ArrayList<>();
        String sql = "SELECT ct.ID_MEDICAMENT, m.NOM_MEDICAMENT, ct.QUANTITE_VENDUE, ct.PRIX_UNITAIRE "
                   + "FROM CONTENIR ct "
                   + "JOIN MEDICAMENT m ON ct.ID_MEDICAMENT = m.ID_MEDICAMENT "
                   + "WHERE ct.ID_VENTE = ? "
                   + "ORDER BY m.NOM_MEDICAMENT";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(new DetailVente(
                        rs.getInt("ID_MEDICAMENT"),
                        rs.getString("NOM_MEDICAMENT"),
                        rs.getInt("QUANTITE_VENDUE"),
                        rs.getDouble("PRIX_UNITAIRE")
                    ));
                }
            }
        }
        return details;
    }

    public static int compterVentes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM VENTE";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public static double calculerChiffreAffaires() throws SQLException {
        String sql = "SELECT IFNULL(SUM(QUANTITE_VENDUE * PRIX_UNITAIRE), 0) FROM CONTENIR";
        Connection con = ConnexionBD.getConnexion();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }
}
