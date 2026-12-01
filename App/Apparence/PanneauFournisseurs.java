package Apparence;

import classes.Fournisseur;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Gestion CIMS des fournisseurs (Règle 4).
 */
public class PanneauFournisseurs extends JPanel {
    private final JTextField champRecherche = StyleUI.creerChamp(16);
    private final JTextField champNom = StyleUI.creerChamp(16);
    private final JTextField champTelephone = StyleUI.creerChamp(14);
    private final JTextField champAdresse = StyleUI.creerChamp(18);

    private final DefaultTableModel modele;
    private final JTable table;
    private Integer idSelectionne = null;

    public PanneauFournisseurs() {
        setLayout(new BorderLayout(14, 14));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Barre supérieure adaptative (GridBagLayout à 2 lignes)
        JPanel haut = StyleUI.creerEnTeteRecherche(
            "Gestion des Fournisseurs (CIMS)",
            champRecherche,
            e -> chargerTable(champRecherche.getText()),
            e -> {
                champRecherche.setText("");
                chargerTable("");
            }
        );
        add(haut, BorderLayout.NORTH);

        String[] colonnes = {"ID", "Nom du fournisseur", "Téléphone", "Adresse"};
        modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(modele);
        StyleUI.styliserTable(table);
        add(StyleUI.creerScrollPane(table), BorderLayout.CENTER);

        JPanel panneauForm = new JPanel(new BorderLayout(12, 12));
        panneauForm.setBackground(StyleUI.COULEUR_CARTE);
        panneauForm.setBorder(StyleUI.creerBordureCarte("Détails du fournisseur"));

        JPanel grille = new JPanel(new GridBagLayout());
        grille.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Nom :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; grille.add(champNom, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Téléphone :"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; grille.add(champTelephone, gbc);
        gbc.gridx = 4; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Adresse :"), gbc);
        gbc.gridx = 5; gbc.weightx = 1.2; grille.add(champAdresse, gbc);

        panneauForm.add(grille, BorderLayout.CENTER);

        JButton btnAjouter = StyleUI.creerBouton("Ajouter", StyleUI.COULEUR_SUCCES);
        JButton btnModifier = StyleUI.creerBouton("Modifier", StyleUI.COULEUR_PRIMAIRE);
        JButton btnSupprimer = StyleUI.creerBouton("Supprimer", StyleUI.COULEUR_DANGER);
        JButton btnVider = StyleUI.creerBouton("Vider", StyleUI.COULEUR_NEUTRE_BTN);
        panneauForm.add(StyleUI.creerBarreBoutonsDroite(btnAjouter, btnModifier, btnSupprimer, btnVider),
            BorderLayout.SOUTH);

        add(panneauForm, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idSelectionne = (Integer) modele.getValueAt(row, 0);
                champNom.setText(String.valueOf(modele.getValueAt(row, 1)));
                Object tel = modele.getValueAt(row, 2);
                Object adr = modele.getValueAt(row, 3);
                champTelephone.setText(tel == null ? "" : String.valueOf(tel));
                champAdresse.setText(adr == null ? "" : String.valueOf(adr));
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
            List<Fournisseur> liste = Fournisseur.rechercher(filtre);
            for (Fournisseur f : liste) {
                modele.addRow(new Object[]{
                    f.getIdFournisseur(),
                    f.getNomFournisseur(),
                    f.getTelephoneFournisseur() == null ? "" : f.getTelephoneFournisseur(),
                    f.getAdresseFournisseur() == null ? "" : f.getAdresseFournisseur()
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des fournisseurs :\n" + ex.getMessage());
        }
    }

    private Fournisseur lireFormulaire() {
        String nom = champNom.getText().trim();
        String tel = champTelephone.getText().trim();
        String adr = champAdresse.getText().trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom du fournisseur est obligatoire.");
        }
        return new Fournisseur(nom, tel, adr);
    }

    private void ajouter() {
        try {
            Fournisseur f = lireFormulaire();
            if (f.ajouter()) {
                StyleUI.afficherInfo(this, "Fournisseur ajouté avec succès.");
                viderFormulaire();
                rafraichir();
            }
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur SQL :\n" + ex.getMessage());
        }
    }

    private void modifier() {
        if (idSelectionne == null) {
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un fournisseur dans le tableau.");
            return;
        }
        try {
            Fournisseur f = lireFormulaire();
            f.setIdFournisseur(idSelectionne);
            if (f.modifier()) {
                StyleUI.afficherInfo(this, "Fournisseur modifié avec succès.");
                viderFormulaire();
                rafraichir();
            }
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur SQL :\n" + ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne == null) {
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un fournisseur à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Confirmer la suppression de ce fournisseur ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Fournisseur f = new Fournisseur();
            f.setIdFournisseur(idSelectionne);
            if (f.supprimer()) {
                StyleUI.afficherInfo(this, "Fournisseur supprimé.");
                viderFormulaire();
                rafraichir();
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this,
                "Impossible de supprimer ce fournisseur (il est probablement lié à un approvisionnement).\n"
                + ex.getMessage());
        }
    }

    private void viderFormulaire() {
        idSelectionne = null;
        champNom.setText("");
        champTelephone.setText("");
        champAdresse.setText("");
        table.clearSelection();
    }
}
