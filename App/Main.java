import Apparence.FenetreConnexion;
import Apparence.StyleUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        StyleUI.initialiserLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            FenetreConnexion fenetre = new FenetreConnexion();
            fenetre.setVisible(true);
        });
    }
}
