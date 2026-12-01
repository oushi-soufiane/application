package Apparence;

import classes.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Tableau de bord : indicateurs globaux et liste des médicaments en stock faible (Règle 14).
 */
public class PanneauTableauDeBord extends JPanel {
    private final JLabel lblNbMeds = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblNbClients = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblNbFournisseurs = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblNbVentes = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblChiffreAffaires = new JLabel("0.00 DH", SwingConstants.CENTER);

    private final DefaultTableModel modeleStockFaible;

    public PanneauTableauDeBord() {
        setLayout(new BorderLayout(16, 16));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Barre de titre + bouton actualiser
        JPanel haut = new JPanel(new BorderLayout(12, 0));
        haut.setOpaque(false);
        JLabel titre = new JLabel("Tableau de bord");
        titre.setFont(StyleUI.POLICE_TITRE_SECTION);
        titre.setForeground(StyleUI.COULEUR_TEXTE);
        JButton btnActualiser = StyleUI.creerBouton("Actualiser", StyleUI.COULEUR_PRIMAIRE);
        btnActualiser.addActionListener(e -> rafraichir());
        haut.add(titre, BorderLayout.WEST);
        haut.add(btnActualiser, BorderLayout.EAST);
        add(haut, BorderLayout.NORTH);

        // Cartes d'indicateurs (grille 6 colonnes : 3 cartes en ligne 1, 2 cartes en ligne 2)
        JPanel panneauKpis = new JPanel(new GridBagLayout());
        panneauKpis.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        ajouterCarte(panneauKpis, gbc, 0, 0, 2, 1.0, new Insets(0, 0, 12, 12),
            creerCarteKpi("Médicaments", lblNbMeds, StyleUI.COULEUR_PRIMAIRE));
        ajouterCarte(panneauKpis, gbc, 2, 0, 2, 1.0, new Insets(0, 0, 12, 12),
            creerCarteKpi("Clients", lblNbClients, new Color(37, 99, 235)));
        ajouterCarte(panneauKpis, gbc, 4, 0, 2, 1.0, new Insets(0, 0, 12, 0),
            creerCarteKpi("Fournisseurs", lblNbFournisseurs, new Color(124, 58, 237)));

        ajouterCarte(panneauKpis, gbc, 0, 1, 3, 1.0, new Insets(0, 0, 0, 12),
            creerCarteKpi("Ventes", lblNbVentes, new Color(217, 119, 6)));
        ajouterCarte(panneauKpis, gbc, 3, 1, 3, 1.0, new Insets(0, 0, 0, 0),
            creerCarteKpi("Chiffre d'affaires", lblChiffreAffaires, StyleUI.COULEUR_SUCCES));

        // Tableau des alertes stock faible
        String[] colonnes = {"ID", "Médicament", "Prix (DH)", "Stock actuel", "Seuil minimal", "État"};
        modeleStockFaible = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tableAlertes = new JTable(modeleStockFaible);
        StyleUI.styliserTable(tableAlertes);

        JPanel panneauAlertes = new JPanel(new BorderLayout(8, 8));
        panneauAlertes.setBackground(StyleUI.COULEUR_CARTE);
        panneauAlertes.setBorder(StyleUI.creerBordureCarte(
            "Médicaments en rupture ou en stock faible (Stock <= Seuil minimal)"));
        panneauAlertes.add(StyleUI.creerScrollPane(tableAlertes), BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.add(panneauKpis, BorderLayout.NORTH);
        centre.add(panneauAlertes, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);
    }

    private void ajouterCarte(JPanel conteneur, GridBagConstraints gbc, int x, int y,
                              int width, double weightx, Insets insets, JPanel carte) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = width;
        gbc.weightx = weightx;
        gbc.insets = insets;
        conteneur.add(carte, gbc);
    }

    private JPanel creerCarteKpi(String libelle, JLabel valeurLabel, Color couleurAccent) {
        JPanel carte = new JPanel(new BorderLayout(6, 10));
        carte.setBackground(StyleUI.COULEUR_CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 1, 1, 1, couleurAccent),
            BorderFactory.createEmptyBorder(16, 14, 16, 14)
        ));

        JLabel lblTitre = new JLabel(libelle, SwingConstants.CENTER);
        lblTitre.setFont(StyleUI.POLICE_SOUS_TITRE);
        lblTitre.setForeground(StyleUI.COULEUR_TEXTE_SECONDAIRE);

        valeurLabel.setFont(StyleUI.POLICE_KPI);
        valeurLabel.setForeground(couleurAccent);

        carte.add(lblTitre, BorderLayout.NORTH);
        carte.add(valeurLabel, BorderLayout.CENTER);
        return carte;
    }

    public void rafraichir() {
        try {
            lblNbMeds.setText(String.valueOf(Medicament.compter()));
            lblNbClients.setText(String.valueOf(Client.compter()));
            lblNbFournisseurs.setText(String.valueOf(Fournisseur.compter()));
            lblNbVentes.setText(String.valueOf(Vente.compterVentes()));
            lblChiffreAffaires.setText(String.format("%.2f DH", Vente.calculerChiffreAffaires()));

            modeleStockFaible.setRowCount(0);
            List<Medicament> faibles = Medicament.listerStockFaible();
            for (Medicament m : faibles) {
                String etat = m.getQuantiteStock() == 0 ? "Rupture" : "Stock faible";
                modeleStockFaible.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNomMedicament(),
                    String.format("%.2f", m.getPrix()),
                    m.getQuantiteStock(),
                    m.getSeuilMinimal(),
                    etat
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement du tableau de bord :\n" + ex.getMessage());
        }
    }
}
