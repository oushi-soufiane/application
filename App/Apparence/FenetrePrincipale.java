package Apparence;

import classes.Pharmacien;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/**
 * Fenêtre principale de l'application regroupant les 5 modules fonctionnels
 * et la déconnexion (Règle 2).
 */
public class FenetrePrincipale extends JFrame {
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_VENTES = "VENTES";
    private static final String CARD_APPRO = "APPRO";
    private static final String CARD_MEDS = "MEDS";
    private static final String CARD_CLIENTS = "CLIENTS";
    private static final String CARD_FOURNISSEURS = "FOURNISSEURS";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panneauContenu = new JPanel(cardLayout);

    private final PanneauTableauDeBord pTableauDeBord;
    private final PanneauVentes pVentes;
    private final PanneauApprovisionnements pAppro;
    private final PanneauMedicaments pMedicaments;
    private final PanneauClients pClients;
    private final PanneauFournisseurs pFournisseurs;

    private final Map<String, JButton> boutonsNav = new LinkedHashMap<>();

    public FenetrePrincipale(Pharmacien pharmacien) {
        super("Gestion de Pharmacie - Espace Pharmacien");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        // Barre supérieure
        JPanel entete = new JPanel(new BorderLayout(16, 0));
        entete.setBackground(StyleUI.COULEUR_PRIMAIRE_FONCE);
        entete.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel titreApp = new JLabel("Gestion de Pharmacie");
        titreApp.setFont(StyleUI.POLICE_TITRE_APP);
        titreApp.setForeground(Color.WHITE);
        entete.add(titreApp, BorderLayout.WEST);

        JPanel zoneUtilisateur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        zoneUtilisateur.setOpaque(false);
        JLabel lblUser = new JLabel("Pharmacien : " + pharmacien.getLoginPharmacien());
        lblUser.setFont(StyleUI.POLICE_SOUS_TITRE);
        lblUser.setForeground(Color.WHITE);
        JButton btnDeconnexion = StyleUI.creerBouton("Déconnexion", StyleUI.COULEUR_DANGER);
        btnDeconnexion.addActionListener(e -> deconnecter());
        zoneUtilisateur.add(lblUser);
        zoneUtilisateur.add(btnDeconnexion);
        entete.add(zoneUtilisateur, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        // Barre latérale de navigation (largeur calculée automatiquement selon les boutons)
        JPanel barreLaterale = new JPanel(new GridBagLayout());
        barreLaterale.setBackground(StyleUI.COULEUR_SIDEBAR);
        barreLaterale.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        GridBagConstraints gbcNav = new GridBagConstraints();
        gbcNav.gridx = 0;
        gbcNav.fill = GridBagConstraints.HORIZONTAL;
        gbcNav.weightx = 1.0;
        gbcNav.insets = new Insets(0, 0, 10, 0);

        int row = 0;
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Tableau de bord", CARD_DASHBOARD);
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Ventes", CARD_VENTES);
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Approvisionnements", CARD_APPRO);
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Médicaments", CARD_MEDS);
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Clients", CARD_CLIENTS);
        row = ajouterBoutonNav(barreLaterale, gbcNav, row, "Fournisseurs", CARD_FOURNISSEURS);

        gbcNav.gridy = row;
        gbcNav.weighty = 1.0;
        gbcNav.fill = GridBagConstraints.BOTH;
        JPanel espaceur = new JPanel();
        espaceur.setOpaque(false);
        barreLaterale.add(espaceur, gbcNav);

        JScrollPane scrollSidebar = new JScrollPane(barreLaterale);
        scrollSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, StyleUI.COULEUR_BORDURE));
        scrollSidebar.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollSidebar.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollSidebar, BorderLayout.WEST);

        // Panneaux centraux
        pTableauDeBord = new PanneauTableauDeBord();
        pVentes = new PanneauVentes(pharmacien);
        pAppro = new PanneauApprovisionnements(pharmacien);
        pMedicaments = new PanneauMedicaments();
        pClients = new PanneauClients();
        pFournisseurs = new PanneauFournisseurs();

        panneauContenu.setBackground(StyleUI.COULEUR_FOND);
        panneauContenu.add(pTableauDeBord, CARD_DASHBOARD);
        panneauContenu.add(pVentes, CARD_VENTES);
        panneauContenu.add(pAppro, CARD_APPRO);
        panneauContenu.add(pMedicaments, CARD_MEDS);
        panneauContenu.add(pClients, CARD_CLIENTS);
        panneauContenu.add(pFournisseurs, CARD_FOURNISSEURS);
        add(panneauContenu, BorderLayout.CENTER);

        afficherVue(CARD_DASHBOARD);
    }

    private int ajouterBoutonNav(JPanel conteneur, GridBagConstraints gbc, int row,
                                 String libelle, String cleCarte) {
        JButton btn = new JButton(libelle);
        btn.setFont(StyleUI.POLICE_BOUTON);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> afficherVue(cleCarte));

        boutonsNav.put(cleCarte, btn);
        gbc.gridy = row;
        conteneur.add(btn, gbc);
        return row + 1;
    }

    private void afficherVue(String cleCarte) {
        for (Map.Entry<String, JButton> entry : boutonsNav.entrySet()) {
            boolean actif = entry.getKey().equals(cleCarte);
            JButton b = entry.getValue();
            if (actif) {
                StyleUI.appliquerCouleurBouton(b, StyleUI.COULEUR_PRIMAIRE, Color.WHITE);
            } else {
                StyleUI.appliquerCouleurBouton(b, Color.WHITE, StyleUI.COULEUR_TEXTE);
            }
        }

        switch (cleCarte) {
            case CARD_DASHBOARD:
                pTableauDeBord.rafraichir();
                break;
            case CARD_VENTES:
                pVentes.rafraichir();
                break;
            case CARD_APPRO:
                pAppro.rafraichir();
                break;
            case CARD_MEDS:
                pMedicaments.rafraichir();
                break;
            case CARD_CLIENTS:
                pClients.rafraichir();
                break;
            case CARD_FOURNISSEURS:
                pFournisseurs.rafraichir();
                break;
            default:
                break;
        }
        cardLayout.show(panneauContenu, cleCarte);
    }

    private void deconnecter() {
        int choix = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vous déconnecter ?",
            "Déconnexion", JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                FenetreConnexion fc = new FenetreConnexion();
                fc.setVisible(true);
            });
        }
    }
}
