package Apparence;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Utilitaires graphiques partagés : Look and Feel Nimbus, polices lisibles (16-18 pt),
 * couleurs contrastées et composants adaptatifs pour écrans standards et HiDPI.
 */
public final class StyleUI {
    public static final Color COULEUR_PRIMAIRE = new Color(15, 118, 110);
    public static final Color COULEUR_PRIMAIRE_FONCE = new Color(17, 94, 89);
    public static final Color COULEUR_FOND = new Color(241, 245, 249);
    public static final Color COULEUR_SIDEBAR = new Color(226, 232, 240);
    public static final Color COULEUR_CARTE = Color.WHITE;
    public static final Color COULEUR_BORDURE = new Color(203, 213, 225);
    public static final Color COULEUR_TEXTE = new Color(15, 23, 42);
    public static final Color COULEUR_TEXTE_SECONDAIRE = new Color(71, 85, 105);
    public static final Color COULEUR_DANGER = new Color(185, 28, 28);
    public static final Color COULEUR_ATTENTION = new Color(180, 83, 9);
    public static final Color COULEUR_SUCCES = new Color(21, 128, 61);
    public static final Color COULEUR_NEUTRE_BTN = new Color(71, 85, 105);

    public static final Font POLICE_TITRE_APP = new Font("SansSerif", Font.BOLD, 24);
    public static final Font POLICE_TITRE_SECTION = new Font("SansSerif", Font.BOLD, 20);
    public static final Font POLICE_SOUS_TITRE = new Font("SansSerif", Font.BOLD, 17);
    public static final Font POLICE_TEXTE = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font POLICE_BOUTON = new Font("SansSerif", Font.BOLD, 16);
    public static final Font POLICE_TABLE = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font POLICE_KPI = new Font("SansSerif", Font.BOLD, 26);

    private StyleUI() {
    }

    /**
     * Applique le Look and Feel Nimbus (ou système en secours) et des polices globales
     * lisibles pour toutes les fenêtres et boîtes de dialogue JOptionPane.
     */
    public static void initialiserLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        UIManager.put("defaultFont", POLICE_TEXTE);
        UIManager.put("control", COULEUR_FOND);
        UIManager.put("text", COULEUR_TEXTE);
        UIManager.put("nimbusBase", COULEUR_PRIMAIRE);
        UIManager.put("nimbusSelectionBackground", COULEUR_PRIMAIRE);
        UIManager.put("nimbusSelectedText", Color.WHITE);

        UIManager.put("Label.font", POLICE_TEXTE);
        UIManager.put("Button.font", POLICE_BOUTON);
        UIManager.put("TextField.font", POLICE_TEXTE);
        UIManager.put("PasswordField.font", POLICE_TEXTE);
        UIManager.put("ComboBox.font", POLICE_TEXTE);
        UIManager.put("Table.font", POLICE_TABLE);
        UIManager.put("TableHeader.font", POLICE_BOUTON);
        UIManager.put("TitledBorder.font", POLICE_SOUS_TITRE);
        UIManager.put("OptionPane.messageFont", POLICE_TEXTE);
        UIManager.put("OptionPane.buttonFont", POLICE_BOUTON);
        UIManager.put("OptionPane.background", COULEUR_CARTE);
        UIManager.put("Panel.background", COULEUR_FOND);
    }

    public static JButton creerBouton(String texte, Color couleurFond) {
        JButton btn = new JButton(texte);
        btn.setFont(POLICE_BOUTON);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(10, 18, 10, 18));
        appliquerCouleurBouton(btn, couleurFond, Color.WHITE);
        return btn;
    }

    /**
     * Configure les peintres Nimbus (et le fallback standard) pour garantir un contraste
     * élevé quelle que soit la couleur de fond choisie.
     */
    public static void appliquerCouleurBouton(JButton btn, Color couleurFond, Color couleurTexte) {
        btn.setBackground(couleurFond);
        btn.setForeground(couleurTexte);
        btn.setOpaque(true);

        Color couleurSurvol = couleurFond.darker();
        Color couleurPresse = couleurSurvol.darker();

        UIDefaults overrides = new UIDefaults();
        Painter<JButton> peintreNormal = (g, c, w, h) -> {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(c.isEnabled() ? couleurFond : COULEUR_BORDURE);
            g.fillRoundRect(0, 0, w, h, 8, 8);
        };
        Painter<JButton> peintreSurvol = (g, c, w, h) -> {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(couleurSurvol);
            g.fillRoundRect(0, 0, w, h, 8, 8);
        };
        Painter<JButton> peintrePresse = (g, c, w, h) -> {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(couleurPresse);
            g.fillRoundRect(0, 0, w, h, 8, 8);
        };

        overrides.put("Button.background", couleurFond);
        overrides.put("Button.textForeground", couleurTexte);
        overrides.put("Button[Enabled].backgroundPainter", peintreNormal);
        overrides.put("Button[Default].backgroundPainter", peintreNormal);
        overrides.put("Button[Default+Focused].backgroundPainter", peintreNormal);
        overrides.put("Button[Focused].backgroundPainter", peintreNormal);
        overrides.put("Button[MouseOver].backgroundPainter", peintreSurvol);
        overrides.put("Button[Default+MouseOver].backgroundPainter", peintreSurvol);
        overrides.put("Button[Focused+MouseOver].backgroundPainter", peintreSurvol);
        overrides.put("Button[Default+Focused+MouseOver].backgroundPainter", peintreSurvol);
        overrides.put("Button[Pressed].backgroundPainter", peintrePresse);
        overrides.put("Button[Default+Pressed].backgroundPainter", peintrePresse);
        overrides.put("Button[Focused+Pressed].backgroundPainter", peintrePresse);
        overrides.put("Button[Default+Focused+Pressed].backgroundPainter", peintrePresse);
        overrides.put("Button[Disabled].backgroundPainter", peintreNormal);
        overrides.put("Button.contentMargins", new Insets(10, 18, 10, 18));

        btn.putClientProperty("Nimbus.Overrides", overrides);
        btn.putClientProperty("Nimbus.Overrides.InheritDefaults", true);
    }

    public static JTextField creerChamp(int colonnes) {
        JTextField champ = new JTextField(colonnes);
        champ.setFont(POLICE_TEXTE);
        champ.setForeground(COULEUR_TEXTE);
        champ.setBackground(Color.WHITE);
        champ.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COULEUR_BORDURE, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return champ;
    }

    public static JPasswordField creerChampMotDePasse(int colonnes) {
        JPasswordField champ = new JPasswordField(colonnes);
        champ.setFont(POLICE_TEXTE);
        champ.setForeground(COULEUR_TEXTE);
        champ.setBackground(Color.WHITE);
        champ.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COULEUR_BORDURE, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return champ;
    }

    public static <T> void styliserCombo(JComboBox<T> combo) {
        combo.setFont(POLICE_TEXTE);
        combo.setBackground(Color.WHITE);
        combo.setForeground(COULEUR_TEXTE);
    }

    public static JLabel creerLabel(String texte) {
        JLabel lbl = new JLabel(texte);
        lbl.setFont(POLICE_TEXTE);
        lbl.setForeground(COULEUR_TEXTE);
        return lbl;
    }

    public static Border creerBordureCarte(String titre) {
        Border ligne = BorderFactory.createLineBorder(COULEUR_BORDURE, 1);
        if (titre == null || titre.isBlank()) {
            return BorderFactory.createCompoundBorder(ligne, BorderFactory.createEmptyBorder(16, 16, 16, 16));
        }
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(ligne, " " + titre + " ",
                0, 0, POLICE_SOUS_TITRE, COULEUR_PRIMAIRE_FONCE),
            BorderFactory.createEmptyBorder(12, 14, 14, 14)
        );
    }

    public static void styliserTable(JTable table) {
        table.setFont(POLICE_TABLE);
        table.setForeground(COULEUR_TEXTE);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(COULEUR_PRIMAIRE);
        table.setSelectionForeground(Color.WHITE);

        FontMetrics fm = table.getFontMetrics(POLICE_TABLE);
        int hauteurLigne = Math.max(38, fm.getHeight() + 14);
        table.setRowHeight(hauteurLigne);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setFont(POLICE_BOUTON);
        header.setBackground(new Color(226, 232, 240));
        header.setForeground(COULEUR_TEXTE);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    comp.setForeground(COULEUR_TEXTE);
                }
                return comp;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane creerScrollPane(Component composant) {
        JScrollPane scroll = new JScrollPane(composant);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        scroll.setBorder(BorderFactory.createLineBorder(COULEUR_BORDURE, 1));
        return scroll;
    }

    /**
     * Crée un en-tête à deux lignes (titre puis barre de recherche) afin d'éviter
     * toute troncature même sur des écrans de 1024 px de large.
     */
    public static JPanel creerEnTeteRecherche(String titreTexte, JTextField champRecherche,
                                              java.awt.event.ActionListener actionChercher,
                                              java.awt.event.ActionListener actionTout) {
        JPanel haut = new JPanel(new GridBagLayout());
        haut.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titre = new JLabel(titreTexte);
        titre.setFont(POLICE_TITRE_SECTION);
        titre.setForeground(COULEUR_TEXTE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        haut.add(titre, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(2, 0, 2, 8);

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        haut.add(creerLabel("Rechercher :"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        champRecherche.addActionListener(actionChercher);
        haut.add(champRecherche, gbc);

        JButton btnRechercher = creerBouton("Chercher", COULEUR_PRIMAIRE);
        btnRechercher.addActionListener(actionChercher);
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        haut.add(btnRechercher, gbc);

        JButton btnTout = creerBouton("Tout afficher", COULEUR_NEUTRE_BTN);
        btnTout.addActionListener(actionTout);
        gbc.gridx = 3;
        gbc.insets = new Insets(2, 0, 2, 0);
        haut.add(btnTout, gbc);

        return haut;
    }

    /**
     * Regroupe des boutons alignés à droite en conservant leur largeur naturelle
     * pour éviter qu'un long libellé n'étire les autres boutons hors de l'écran.
     */
    public static JPanel creerBarreBoutonsDroite(JButton... boutons) {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        barre.setOpaque(false);
        for (JButton b : boutons) {
            barre.add(b);
        }
        return barre;
    }

    public static void afficherErreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void afficherInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void afficherAlerte(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Alerte Stock", JOptionPane.WARNING_MESSAGE);
    }
}
