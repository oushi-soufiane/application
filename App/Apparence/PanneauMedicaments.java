package Apparence;

import classes.Medicament;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Gestion CIMS des médicaments (Règles 4, 5 et 13).
 */
public class PanneauMedicaments extends JPanel {
    private final JTextField champRecherche = StyleUI.creerChamp(16);
    private final JTextField champNom = StyleUI.creerChamp(16);
    private final JTextField champPrix = StyleUI.creerChamp(10);
    private final JTextField champStock = StyleUI.creerChamp(10);
    private final JTextField champSeuil = StyleUI.creerChamp(10);

    private final DefaultTableModel modele;
    private final JTable table;
    private Integer idSelectionne = null;

    public PanneauMedicaments() {
        setLayout(new BorderLayout(14, 14));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Barre supérieure adaptative (GridBagLayout à 2 lignes)
        JPanel haut = StyleUI.creerEnTeteRecherche(
            "Gestion des Médicaments (CIMS)",
            champRecherche,
            e -> chargerTable(champRecherche.getText()),
            e -> {
                champRecherche.setText("");
                chargerTable("");
            }
        );
        add(haut, BorderLayout.NORTH);

        // Tableau
        String[] colonnes = {"ID", "Nom du médicament", "Prix (DH)", "Stock", "Seuil minimal", "État du stock"};
        modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(modele);
        StyleUI.styliserTable(table);
        add(StyleUI.creerScrollPane(table), BorderLayout.CENTER);

        // Formulaire CIMS avec GridBagLayout
        JPanel panneauForm = new JPanel(new BorderLayout(12, 12));
        panneauForm.setBackground(StyleUI.COULEUR_CARTE);
        panneauForm.setBorder(StyleUI.creerBordureCarte("Détails du médicament"));

        JPanel grille = new JPanel(new GridBagLayout());
        grille.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Nom :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; grille.add(champNom, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Prix (DH) :"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; grille.add(champPrix, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Quantité en stock :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; grille.add(champStock, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Seuil minimal :"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; grille.add(champSeuil, gbc);

        panneauForm.add(grille, BorderLayout.CENTER);

        JButton btnAjouter = StyleUI.creerBouton("Ajouter", StyleUI.COULEUR_SUCCES);
        JButton btnModifier = StyleUI.creerBouton("Modifier", StyleUI.COULEUR_PRIMAIRE);
        JButton btnSupprimer = StyleUI.creerBouton("Supprimer", StyleUI.COULEUR_DANGER);
        JButton btnVider = StyleUI.creerBouton("Vider", StyleUI.COULEUR_NEUTRE_BTN);
        panneauForm.add(StyleUI.creerBarreBoutonsDroite(btnAjouter, btnModifier, btnSupprimer, btnVider),
            BorderLayout.SOUTH);

        add(panneauForm, BorderLayout.SOUTH);

        // Événements

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idSelectionne = (Integer) modele.getValueAt(row, 0);
                champNom.setText(String.valueOf(modele.getValueAt(row, 1)));
                champPrix.setText(String.valueOf(modele.getValueAt(row, 2)).replace(",", "."));
                champStock.setText(String.valueOf(modele.getValueAt(row, 3)));
                champSeuil.setText(String.valueOf(modele.getValueAt(row, 4)));
            }
        });

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> viderFormulaire());
    }

    public void rafraichir() {
        chargerTable(champRecherche.getText());
    }

    private void chargerTable(String filtre) {
        try {
            modele.setRowCount(0);
            List<Medicament> liste = Medicament.rechercher(filtre);
            for (Medicament m : liste) {
                modele.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNomMedicament(),
                    String.format(java.util.Locale.US, "%.2f", m.getPrix()),
                    m.getQuantiteStock(),
                    m.getSeuilMinimal(),
                    m.getEtatStock()
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des médicaments :\n" + ex.getMessage());
        }
    }

    private Medicament lireFormulaire() {
        String nom = champNom.getText().trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom du médicament est obligatoire.");
        }
        double prix = Double.parseDouble(champPrix.getText().trim().replace(",", "."));
        int stock = Integer.parseInt(champStock.getText().trim());
        int seuil = Integer.parseInt(champSeuil.getText().trim());
        if (prix < 0 || stock < 0 || seuil < 0) {
            throw new IllegalArgumentException("Le prix, le stock et le seuil minimal doivent être >= 0.");
        }
        return new Medicament(nom, prix, stock, seuil);
    }

    private void ajouter() {
        try {
            Medicament m = lireFormulaire();
            if (m.ajouter()) {
                StyleUI.afficherInfo(this, "Médicament ajouté avec succès.");
                viderFormulaire();
                rafraichir();
            }
        } catch (NumberFormatException ex) {
            StyleUI.afficherErreur(this, "Veuillez saisir des valeurs numériques valides (prix, stock, seuil).");
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur SQL :\n" + ex.getMessage());
        }
    }

    private void modifier() {
        if (idSelectionne == null) {
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un médicament dans le tableau.");
            return;
        }
        try {
            Medicament m = lireFormulaire();
            m.setIdMedicament(idSelectionne);
            if (m.modifier()) {
                StyleUI.afficherInfo(this, "Médicament modifié avec succès.");
                viderFormulaire();
                rafraichir();
            }
        } catch (NumberFormatException ex) {
            StyleUI.afficherErreur(this, "Veuillez saisir des valeurs numériques valides (prix, stock, seuil).");
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur SQL :\n" + ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne == null) {
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un médicament à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Confirmer la suppression de ce médicament ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Medicament m = new Medicament();
            m.setIdMedicament(idSelectionne);
            if (m.supprimer()) {
                StyleUI.afficherInfo(this, "Médicament supprimé.");
                viderFormulaire();
                rafraichir();
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this,
                "Impossible de supprimer ce médicament (il est probablement lié à une vente ou un approvisionnement).\n"
                + ex.getMessage());
        }
    }

    private void viderFormulaire() {
        idSelectionne = null;
        champNom.setText("");
        champPrix.setText("");
        champStock.setText("");
        champSeuil.setText("");
        table.clearSelection();
    }
}
