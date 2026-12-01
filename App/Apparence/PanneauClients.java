package Apparence;

import classes.Client;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Gestion CIMS des clients (Règle 4 et Règle 9 - protection du client de passage).
 */
public class PanneauClients extends JPanel {
    private final JTextField champRecherche = StyleUI.creerChamp(16);
    private final JTextField champNom = StyleUI.creerChamp(16);
    private final JTextField champPrenom = StyleUI.creerChamp(16);
    private final JTextField champTelephone = StyleUI.creerChamp(14);

    private final DefaultTableModel modele;
    private final JTable table;
    private Integer idSelectionne = null;

    public PanneauClients() {
        setLayout(new BorderLayout(14, 14));
        setBackground(StyleUI.COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Barre supérieure adaptative (GridBagLayout à 2 lignes)
        JPanel haut = StyleUI.creerEnTeteRecherche(
            "Gestion des Clients (CIMS)",
            champRecherche,
            e -> chargerTable(champRecherche.getText()),
            e -> {
                champRecherche.setText("");
                chargerTable("");
            }
        );
        add(haut, BorderLayout.NORTH);

        String[] colonnes = {"ID", "Nom", "Prénom", "Téléphone"};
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
        panneauForm.setBorder(StyleUI.creerBordureCarte("Détails du client"));

        JPanel grille = new JPanel(new GridBagLayout());
        grille.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Nom :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; grille.add(champNom, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Prénom :"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; grille.add(champPrenom, gbc);
        gbc.gridx = 4; gbc.weightx = 0.0; grille.add(StyleUI.creerLabel("Téléphone :"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.8; grille.add(champTelephone, gbc);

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
                champPrenom.setText(String.valueOf(modele.getValueAt(row, 2)));
                Object tel = modele.getValueAt(row, 3);
                champTelephone.setText(tel == null ? "" : String.valueOf(tel));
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
            List<Client> liste = Client.rechercher(filtre);
            for (Client c : liste) {
                modele.addRow(new Object[]{
                    c.getIdClient(),
                    c.getNomClient(),
                    c.getPrenomClient(),
                    c.getTelephoneClient() == null ? "" : c.getTelephoneClient()
                });
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, "Erreur lors du chargement des clients :\n" + ex.getMessage());
        }
    }

    private Client lireFormulaire() {
        String nom = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        String tel = champTelephone.getText().trim();
        if (nom.isEmpty() || prenom.isEmpty()) {
            throw new IllegalArgumentException("Le nom et le prénom du client sont obligatoires.");
        }
        return new Client(nom, prenom, tel);
    }

    private void ajouter() {
        try {
            Client c = lireFormulaire();
            if (c.ajouter()) {
                StyleUI.afficherInfo(this, "Client ajouté avec succès.");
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
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un client dans le tableau.");
            return;
        }
        try {
            Client c = lireFormulaire();
            c.setIdClient(idSelectionne);
            if (c.modifier()) {
                StyleUI.afficherInfo(this, "Client modifié avec succès.");
                viderFormulaire();
                rafraichir();
            }
        } catch (IllegalArgumentException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this, ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne == null) {
            StyleUI.afficherErreur(this, "Sélectionnez d'abord un client à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Confirmer la suppression de ce client ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Client c = new Client();
            c.setIdClient(idSelectionne);
            if (c.supprimer()) {
                StyleUI.afficherInfo(this, "Client supprimé.");
                viderFormulaire();
                rafraichir();
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this,
                "Impossible de supprimer ce client :\n" + ex.getMessage());
        }
    }

    private void viderFormulaire() {
        idSelectionne = null;
        champNom.setText("");
        champPrenom.setText("");
        champTelephone.setText("");
        table.clearSelection();
    }
}
