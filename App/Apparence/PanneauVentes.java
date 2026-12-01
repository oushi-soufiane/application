package Apparence;

import classes.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Gestion des ventes : panier multi-médicaments, contrôle du stock, calcul automatique,
 * décrémentation et alerte de stock faible (Règles 6, 7, 8, 9, 10 et 13).
 */
public class PanneauVentes extends JPanel {
    private final Pharmacien pharmacienConnecte;
    private final Panier panier = new Panier();

    private final JComboBox<Client> comboClient = new JComboBox<>();
    private final JComboBox<Medicament> comboMedicament = new JComboBox<>();
    private final JTextField champQuantite = StyleUI.creerChamp(6);
    private final JLabel lblTotalPanier = new JLabel("Total : 0.00 DH");

    private final DefaultTableModel modelePanier;
    private final JTable tablePanier;

    private final DefaultTableModel modeleHistorique;
    private final JTable tableHistorique;
    private final DefaultTableModel modeleDetails;

    public PanneauVentes(Pharmacien pharmacienConnecte) {
        this.pharmacienConnecte = pharmacienConnecte;

        setLayout(new BorderLayout(14, 14));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Gestion des Ventes");
        titre.setFont(StyleUI.POLICE_TITRE_SECTION);
        titre.setForeground(StyleUI.COULEUR_TEXTE);
        add(titre, BorderLayout.NORTH);

        // Partie supérieure : Nouvelle vente (Panier)
        JPanel panneauNouvelleVente = new JPanel(new BorderLayout(12, 12));
        panneauNouvelleVente.setBackground(StyleUI.COULEUR_CARTE);
        panneauNouvelleVente.setBorder(StyleUI.creerBordureCarte("Nouvelle vente"));

        StyleUI.styliserCombo(comboClient);
        StyleUI.styliserCombo(comboMedicament);
        champQuantite.setText("1");

        JPanel barreSelection = new JPanel(new GridBagLayout());
        barreSelection.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.0; barreSelection.add(StyleUI.creerLabel("Client :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; barreSelection.add(comboClient, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; barreSelection.add(StyleUI.creerLabel("Médicament :"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.4; barreSelection.add(comboMedicament, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.0; barreSelection.add(StyleUI.creerLabel("Qté :"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4; barreSelection.add(champQuantite, gbc);
        JButton btnAjouterPanier = StyleUI.creerBouton("Ajouter au panier", StyleUI.COULEUR_PRIMAIRE);
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        barreSelection.add(btnAjouterPanier, gbc);

        panneauNouvelleVente.add(barreSelection, BorderLayout.NORTH);

        String[] colPanier = {"ID", "Médicament", "Prix unitaire (DH)", "Quantité", "Sous-total (DH)"};
        modelePanier = new DefaultTableModel(colPanier, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablePanier = new JTable(modelePanier);
        StyleUI.styliserTable(tablePanier);
        panneauNouvelleVente.add(StyleUI.creerScrollPane(tablePanier), BorderLayout.CENTER);

        JPanel piedPanier = new JPanel(new GridBagLayout());
        piedPanier.setOpaque(false);
        GridBagConstraints gbcPied = new GridBagConstraints();
        gbcPied.insets = new Insets(4, 0, 0, 0);

        lblTotalPanier.setFont(StyleUI.POLICE_TITRE_SECTION);
        lblTotalPanier.setForeground(StyleUI.COULEUR_PRIMAIRE_FONCE);
        gbcPied.gridx = 0;
        gbcPied.gridy = 0;
        gbcPied.weightx = 1.0;
        gbcPied.anchor = GridBagConstraints.WEST;
        piedPanier.add(lblTotalPanier, gbcPied);

        JButton btnRetirer = StyleUI.creerBouton("Retirer ligne", StyleUI.COULEUR_ATTENTION);
        JButton btnVider = StyleUI.creerBouton("Vider panier", StyleUI.COULEUR_NEUTRE_BTN);
        JButton btnValider = StyleUI.creerBouton("Valider la vente", StyleUI.COULEUR_SUCCES);
        gbcPied.gridx = 0;
        gbcPied.gridy = 1;
        gbcPied.weightx = 1.0;
        gbcPied.anchor = GridBagConstraints.EAST;
        piedPanier.add(StyleUI.creerBarreBoutonsDroite(btnRetirer, btnVider, btnValider), gbcPied);
        panneauNouvelleVente.add(piedPanier, BorderLayout.SOUTH);

        // Partie inférieure : Historique + Détail du ticket sélectionné
        JPanel panneauHistorique = new JPanel(new GridLayout(1, 2, 14, 14));
        panneauHistorique.setOpaque(false);

        String[] colHist = {"N° Vente", "Date", "Client", "Pharmacien", "Total (DH)"};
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
        blocHist.setBorder(StyleUI.creerBordureCarte("Historique des ventes"));
        blocHist.add(StyleUI.creerScrollPane(tableHistorique), BorderLayout.CENTER);

        String[] colDet = {"Médicament", "Quantité", "Prix unitaire (DH)", "Sous-total (DH)"};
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
        blocDet.setBorder(StyleUI.creerBordureCarte("Détails de la vente sélectionnée"));
        blocDet.add(StyleUI.creerScrollPane(tableDetails), BorderLayout.CENTER);

        panneauHistorique.add(blocHist);
        panneauHistorique.add(blocDet);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panneauNouvelleVente, panneauHistorique);
        split.setResizeWeight(0.5);
        split.setContinuousLayout(true);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        // Événements
        btnAjouterPanier.addActionListener(e -> ajouterAuPanier());
        btnRetirer.addActionListener(e -> retirerDuPanier());
        btnVider.addActionListener(e -> {
            panier.vider();
            actualiserVuePanier();
        });
        btnValider.addActionListener(e -> validerVente());

        tableHistorique.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableHistorique.getSelectedRow() >= 0) {
                int idVente = (Integer) modeleHistorique.getValueAt(tableHistorique.getSelectedRow(), 0);
                chargerDetailsVente(idVente);
            }
        });
    }

    public void rafraichir() {
        try {
            comboClient.removeAllItems();
            for (Client c : Client.listerTous()) {
                comboClient.addItem(c);
            }

            comboMedicament.removeAllItems();
            for (Medicament m : Medicament.listerTous()) {
                comboMedicament.addItem(m);
            }

            chargerHistorique();
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des ventes :\n" + ex.getMessage());
        }
    }

    private void ajouterAuPanier() {
        try {
            Medicament med = (Medicament) comboMedicament.getSelectedItem();
            int qte = Integer.parseInt(champQuantite.getText().trim());
            panier.ajouterMedicament(med, qte);
            actualiserVuePanier();
            champQuantite.setText("1");
        } catch (NumberFormatException ex) {
            StyleUI.afficherErreur(this, "Veuillez saisir une quantité entière valide.");
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        }
    }

    private void retirerDuPanier() {
        int row = tablePanier.getSelectedRow();
        if (row < 0) {
            StyleUI.afficherErreur(this, "Sélectionnez une ligne dans le panier à retirer.");
            return;
        }
        int idMed = (Integer) modelePanier.getValueAt(row, 0);
        panier.retirerMedicament(idMed);
        actualiserVuePanier();
    }

    private void actualiserVuePanier() {
        modelePanier.setRowCount(0);
        for (Panier.LignePanier l : panier.getLignes()) {
            modelePanier.addRow(new Object[]{
                l.getMedicament().getIdMedicament(),
                l.getMedicament().getNomMedicament(),
                String.format("%.2f", l.getPrixUnitaire()),
                l.getQuantite(),
                String.format("%.2f", l.getSousTotal())
            });
        }
        lblTotalPanier.setText(String.format("Total : %.2f DH", panier.getMontantTotal()));
    }

    private void validerVente() {
        Client client = (Client) comboClient.getSelectedItem();
        if (client == null) {
            StyleUI.afficherErreur(this, "Veuillez sélectionner un client.");
            return;
        }
        try {
            Vente.ResultatVente res = Vente.enregistrerVente(
                client.getIdClient(),
                pharmacienConnecte.getIdPharmacien(),
                panier
            );

            StyleUI.afficherInfo(this,
                String.format("Vente n°%d enregistrée avec succès !\nMontant total : %.2f DH",
                    res.getIdVente(), res.getMontantTotal()));

            if (!res.getAlertesStockFaible().isEmpty()) {
                StringBuilder sb = new StringBuilder("Attention - Médicaments en stock faible (<= seuil minimal) :\n");
                for (Medicament m : res.getAlertesStockFaible()) {
                    sb.append(String.format("- %s : stock restant = %d (seuil = %d)\n",
                        m.getNomMedicament(), m.getQuantiteStock(), m.getSeuilMinimal()));
                }
                StyleUI.afficherAlerte(this, sb.toString());
            }

            panier.vider();
            actualiserVuePanier();
            rafraichir();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors de l'enregistrement de la vente :\n" + ex.getMessage());
        }
    }

    private void chargerHistorique() throws SQLException {
        modeleHistorique.setRowCount(0);
        modeleDetails.setRowCount(0);
        List<Vente> ventes = Vente.listerVentes();
        for (Vente v : ventes) {
            modeleHistorique.addRow(new Object[]{
                v.getIdVente(),
                v.getDateVente(),
                v.getNomClient(),
                v.getLoginPharmacien(),
                String.format("%.2f", v.getMontantTotal())
            });
        }
    }

    private void chargerDetailsVente(int idVente) {
        try {
            modeleDetails.setRowCount(0);
            for (Vente.DetailVente d : Vente.listerDetailsVente(idVente)) {
                modeleDetails.addRow(new Object[]{
                    d.getNomMedicament(),
                    d.getQuantiteVendue(),
                    String.format("%.2f", d.getPrixUnitaire()),
                    String.format("%.2f", d.getSousTotal())
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des détails :\n" + ex.getMessage());
        }
    }
}
