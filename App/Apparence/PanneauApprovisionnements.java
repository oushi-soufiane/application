package Apparence;

import classes.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Gestion des approvisionnements (Règles 11 et 12).
 */
public class PanneauApprovisionnements extends JPanel {
    private final Pharmacien pharmacienConnecte;
    private final List<Approvisionnement.LigneAppro> lignesEnCours = new ArrayList<>();

    private final JComboBox<Fournisseur> comboFournisseur = new JComboBox<>();
    private final JTextField champDate = StyleUI.creerChamp(10);
    private final JComboBox<Medicament> comboMedicament = new JComboBox<>();
    private final JTextField champQuantite = StyleUI.creerChamp(6);

    private final DefaultTableModel modeleLignes;
    private final JTable tableLignes;

    private final DefaultTableModel modeleHistorique;
    private final JTable tableHistorique;
    private final DefaultTableModel modeleDetails;

    public PanneauApprovisionnements(Pharmacien pharmacienConnecte) {
        this.pharmacienConnecte = pharmacienConnecte;

        setLayout(new BorderLayout(14, 14));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Gestion des Approvisionnements");
        titre.setFont(StyleUI.POLICE_TITRE_SECTION);
        titre.setForeground(StyleUI.COULEUR_TEXTE);
        add(titre, BorderLayout.NORTH);

        // Formulaire de réception avec GridBagLayout sur 2 lignes
        JPanel panneauReception = new JPanel(new BorderLayout(12, 12));
        panneauReception.setBackground(StyleUI.COULEUR_CARTE);
        panneauReception.setBorder(StyleUI.creerBordureCarte("Enregistrer une livraison fournisseur"));

        StyleUI.styliserCombo(comboFournisseur);
        StyleUI.styliserCombo(comboMedicament);
        champDate.setText(LocalDate.now().toString());
        champQuantite.setText("10");

        JPanel barreHaut = new JPanel(new GridBagLayout());
        barreHaut.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.0; barreHaut.add(StyleUI.creerLabel("Fournisseur :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; barreHaut.add(comboFournisseur, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; barreHaut.add(StyleUI.creerLabel("Date (AAAA-MM-JJ) :"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 2; gbc.weightx = 0.7; barreHaut.add(champDate, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.weightx = 0.0; barreHaut.add(StyleUI.creerLabel("Médicament :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; barreHaut.add(comboMedicament, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; barreHaut.add(StyleUI.creerLabel("Qté reçue :"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; barreHaut.add(champQuantite, gbc);

        JButton btnAjouterLigne = StyleUI.creerBouton("Ajouter à la livraison", StyleUI.COULEUR_PRIMAIRE);
        gbc.gridx = 4; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        barreHaut.add(btnAjouterLigne, gbc);

        panneauReception.add(barreHaut, BorderLayout.NORTH);

        String[] colLignes = {"ID", "Médicament", "Stock actuel", "Quantité reçue"};
        modeleLignes = new DefaultTableModel(colLignes, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableLignes = new JTable(modeleLignes);
        StyleUI.styliserTable(tableLignes);
        panneauReception.add(StyleUI.creerScrollPane(tableLignes), BorderLayout.CENTER);

        JButton btnRetirer = StyleUI.creerBouton("Retirer ligne", StyleUI.COULEUR_ATTENTION);
        JButton btnVider = StyleUI.creerBouton("Vider", StyleUI.COULEUR_NEUTRE_BTN);
        JButton btnValider = StyleUI.creerBouton("Valider l'approvisionnement", StyleUI.COULEUR_SUCCES);
        panneauReception.add(StyleUI.creerBarreBoutonsDroite(btnRetirer, btnVider, btnValider),
            BorderLayout.SOUTH);

        // Historique et détails
        JPanel panneauHistorique = new JPanel(new GridLayout(1, 2, 14, 14));
        panneauHistorique.setOpaque(false);

        String[] colHist = {"N° Appro", "Date réception", "Fournisseur", "Pharmacien", "Total boîtes"};
        modeleHistorique = new DefaultTableModel(colHist, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableHistorique = new JTable(modeleHistorique);
        StyleUI.styliserTable(tableHistorique);
        JPanel blocHist = new JPanel(new BorderLayout());
        blocHist.setBackground(StyleUI.COULEUR_CARTE);
        blocHist.setBorder(StyleUI.creerBordureCarte("Historique des approvisionnements"));
        blocHist.add(StyleUI.creerScrollPane(tableHistorique), BorderLayout.CENTER);

        String[] colDet = {"Médicament", "Quantité reçue"};
        modeleDetails = new DefaultTableModel(colDet, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tableDetails = new JTable(modeleDetails);
        StyleUI.styliserTable(tableDetails);
        JPanel blocDet = new JPanel(new BorderLayout());
        blocDet.setBackground(StyleUI.COULEUR_CARTE);
        blocDet.setBorder(StyleUI.creerBordureCarte("Détails de la livraison sélectionnée"));
        blocDet.add(StyleUI.creerScrollPane(tableDetails), BorderLayout.CENTER);

        panneauHistorique.add(blocHist);
        panneauHistorique.add(blocDet);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panneauReception, panneauHistorique);
        split.setResizeWeight(0.5);
        split.setContinuousLayout(true);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        btnAjouterLigne.addActionListener(e -> ajouterLigne());
        btnRetirer.addActionListener(e -> retirerLigne());
        btnVider.addActionListener(e -> {
            lignesEnCours.clear();
            actualiserVueLignes();
        });
        btnValider.addActionListener(e -> validerAppro());

        tableHistorique.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableHistorique.getSelectedRow() >= 0) {
                int idAppro = (Integer) modeleHistorique.getValueAt(tableHistorique.getSelectedRow(), 0);
                chargerDetailsAppro(idAppro);
            }
        });
    }

    public void rafraichir() {
        try {
            comboFournisseur.removeAllItems();
            for (Fournisseur f : Fournisseur.listerTous()) {
                comboFournisseur.addItem(f);
            }

            comboMedicament.removeAllItems();
            for (Medicament m : Medicament.listerTous()) {
                comboMedicament.addItem(m);
            }

            chargerHistorique();
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des approvisionnements :\n" + ex.getMessage());
        }
    }

    private void ajouterLigne() {
        Medicament med = (Medicament) comboMedicament.getSelectedItem();
        if (med == null) {
            StyleUI.afficherErreur(this, "Sélectionnez un médicament.");
            return;
        }
        try {
            int qte = Integer.parseInt(champQuantite.getText().trim());
            if (qte <= 0) {
                StyleUI.afficherErreur(this, "La quantité reçue doit être supérieure à 0.");
                return;
            }
            for (Approvisionnement.LigneAppro l : lignesEnCours) {
                if (l.getMedicament().getIdMedicament() == med.getIdMedicament()) {
                    l.setQuantiteRecue(l.getQuantiteRecue() + qte);
                    actualiserVueLignes();
                    return;
                }
            }
            lignesEnCours.add(new Approvisionnement.LigneAppro(med, qte));
            actualiserVueLignes();
        } catch (NumberFormatException ex) {
            StyleUI.afficherErreur(this, "Veuillez saisir une quantité entière valide.");
        }
    }

    private void retirerLigne() {
        int row = tableLignes.getSelectedRow();
        if (row < 0) {
            StyleUI.afficherErreur(this, "Sélectionnez une ligne à retirer.");
            return;
        }
        lignesEnCours.remove(row);
        actualiserVueLignes();
    }

    private void actualiserVueLignes() {
        modeleLignes.setRowCount(0);
        for (Approvisionnement.LigneAppro l : lignesEnCours) {
            modeleLignes.addRow(new Object[]{
                l.getMedicament().getIdMedicament(),
                l.getMedicament().getNomMedicament(),
                l.getMedicament().getQuantiteStock(),
                l.getQuantiteRecue()
            });
        }
    }

    private void validerAppro() {
        Fournisseur fournisseur = (Fournisseur) comboFournisseur.getSelectedItem();
        if (fournisseur == null) {
            StyleUI.afficherErreur(this, "Aucun fournisseur sélectionné (Règle 11).");
            return;
        }
        try {
            Date dateReception = Date.valueOf(champDate.getText().trim());
            int idAppro = Approvisionnement.enregistrerApprovisionnement(
                fournisseur.getIdFournisseur(),
                pharmacienConnecte.getIdPharmacien(),
                dateReception,
                lignesEnCours
            );
            StyleUI.afficherInfo(this,
                "Approvisionnement n°" + idAppro + " enregistré !\nLe stock a été mis à jour automatiquement.");
            lignesEnCours.clear();
            actualiserVueLignes();
            rafraichir();
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this,
                "Vérifiez les données saisies (format de date attendu : AAAA-MM-JJ).\n" + ex.getMessage());
        } catch (IllegalStateException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur SQL :\n" + ex.getMessage());
        }
    }

    private void chargerHistorique() throws SQLException {
        modeleHistorique.setRowCount(0);
        modeleDetails.setRowCount(0);
        for (Approvisionnement a : Approvisionnement.listerApprovisionnements()) {
            modeleHistorique.addRow(new Object[]{
                a.getIdApprovisionnement(),
                a.getDateReception(),
                a.getNomFournisseur(),
                a.getLoginPharmacien(),
                a.getTotalBoites()
            });
        }
    }

    private void chargerDetailsAppro(int idAppro) {
        try {
            modeleDetails.setRowCount(0);
            for (Approvisionnement.DetailAppro d : Approvisionnement.listerDetailsApprovisionnement(idAppro)) {
                modeleDetails.addRow(new Object[]{
                    d.getNomMedicament(),
                    d.getQuantiteRecue()
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des détails :\n" + ex.getMessage());
        }
    }
}
