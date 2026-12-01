package Apparence;

import classes.Pharmacien;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

/**
 * Écran d'authentification du pharmacien (Règles 1 et 3 : maximum 3 tentatives).
 */
public class FenetreConnexion extends JFrame {
    private static final int MAX_TENTATIVES = 3;

    private final JTextField champLogin;
    private final JPasswordField champMotDePasse;
    private final JButton btnConnexion;
    private final JLabel lblStatut;
    private int echecs = 0;

    public FenetreConnexion() {
        super("Gestion de Pharmacie - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel fond = new JPanel(new GridBagLayout());
        fond.setBackground(StyleUI.COULEUR_FOND);
        fond.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel carte = new JPanel(new BorderLayout(0, 24));
        carte.setBackground(StyleUI.COULEUR_CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(StyleUI.COULEUR_BORDURE, 1),
            BorderFactory.createEmptyBorder(36, 48, 36, 48)
        ));

        // En-tête
        JPanel entete = new JPanel(new GridLayout(2, 1, 0, 8));
        entete.setOpaque(false);
        JLabel titre = new JLabel("Gestion de Pharmacie", SwingConstants.CENTER);
        titre.setFont(StyleUI.POLICE_TITRE_APP);
        titre.setForeground(StyleUI.COULEUR_PRIMAIRE);
        JLabel sousTitre = new JLabel("Authentification du pharmacien", SwingConstants.CENTER);
        sousTitre.setFont(StyleUI.POLICE_TEXTE);
        sousTitre.setForeground(StyleUI.COULEUR_TEXTE_SECONDAIRE);
        entete.add(titre);
        entete.add(sousTitre);
        carte.add(entete, BorderLayout.NORTH);

        // Formulaire central avec GridBagLayout
        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        champLogin = StyleUI.creerChamp(22);
        champMotDePasse = StyleUI.creerChampMotDePasse(22);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        formulaire.add(StyleUI.creerLabel("Login :"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formulaire.add(champLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        formulaire.add(StyleUI.creerLabel("Mot de passe :"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formulaire.add(champMotDePasse, gbc);

        lblStatut = new JLabel("Tentatives restantes : " + MAX_TENTATIVES, SwingConstants.CENTER);
        lblStatut.setFont(StyleUI.POLICE_TEXTE);
        lblStatut.setForeground(StyleUI.COULEUR_TEXTE_SECONDAIRE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 10, 4, 10);
        formulaire.add(lblStatut, gbc);

        carte.add(formulaire, BorderLayout.CENTER);

        // Bouton de connexion
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        bas.setOpaque(false);
        btnConnexion = StyleUI.creerBouton("Se connecter", StyleUI.COULEUR_PRIMAIRE);
        bas.add(btnConnexion);
        carte.add(bas, BorderLayout.SOUTH);

        GridBagConstraints gbcCarte = new GridBagConstraints();
        gbcCarte.gridx = 0;
        gbcCarte.gridy = 0;
        gbcCarte.anchor = GridBagConstraints.CENTER;
        fond.add(carte, gbcCarte);

        JScrollPane scroll = new JScrollPane(fond);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);

        ActionListener actionConnexion = e -> tenterConnexion();
        btnConnexion.addActionListener(actionConnexion);
        champMotDePasse.addActionListener(actionConnexion);
    }

    private void tenterConnexion() {
        String login = champLogin.getText().trim();
        String mdp = new String(champMotDePasse.getPassword());

        if (login.isEmpty() || mdp.isEmpty()) {
            StyleUI.afficherErreur(this, "Veuillez saisir votre login et votre mot de passe.");
            return;
        }

        try {
            Pharmacien pharmacien = Pharmacien.authentifier(login, mdp);
            if (pharmacien != null) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    FenetrePrincipale fp = new FenetrePrincipale(pharmacien);
                    fp.setVisible(true);
                });
            } else {
                echecs++;
                int restantes = MAX_TENTATIVES - echecs;
                champMotDePasse.setText("");

                if (restantes > 0) {
                    lblStatut.setText("Identifiants incorrects. Tentatives restantes : " + restantes);
                    lblStatut.setForeground(StyleUI.COULEUR_ATTENTION);
                    StyleUI.afficherErreur(this,
                        "Login ou mot de passe incorrect. Il vous reste " + restantes + " tentative(s).");
                } else {
                    lblStatut.setText("Accès refusé après 3 échecs.");
                    lblStatut.setForeground(StyleUI.COULEUR_DANGER);
                    champLogin.setEnabled(false);
                    champMotDePasse.setEnabled(false);
                    btnConnexion.setEnabled(false);
                    StyleUI.afficherErreur(this,
                        "Accès refusé : nombre maximal de 3 tentatives atteint (Règle 3).");
                }
            }
        } catch (SQLException ex) {
            StyleUI.afficherErreur(this,
                "Impossible de contacter la base de données MySQL :\n" + ex.getMessage());
        }
    }
}
