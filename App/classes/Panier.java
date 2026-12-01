package classes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente le panier d'une vente en cours (Règles 6, 7 et 8).
 */
public class Panier {

    public static class LignePanier {
        private final Medicament medicament;
        private int quantite;
        private final double prixUnitaire;

        public LignePanier(Medicament medicament, int quantite) {
            this.medicament = medicament;
            this.quantite = quantite;
            this.prixUnitaire = medicament.getPrix();
        }

        public Medicament getMedicament() {
            return medicament;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public double getPrixUnitaire() {
            return prixUnitaire;
        }

        /**
         * Donnée calculée sous_total_vente : quantite_vendue * prix_unitaire.
         */
        public double getSousTotal() {
            return quantite * prixUnitaire;
        }
    }

    private final List<LignePanier> lignes = new ArrayList<>();

    /**
     * Ajoute un médicament au panier en vérifiant la règle 7 (stock suffisant).
     */
    public void ajouterMedicament(Medicament med, int quantite) {
        if (med == null) {
            throw new IllegalArgumentException("Veuillez sélectionner un médicament.");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0.");
        }

        for (LignePanier ligne : lignes) {
            if (ligne.getMedicament().getIdMedicament() == med.getIdMedicament()) {
                int nouvelleQuantite = ligne.getQuantite() + quantite;
                if (nouvelleQuantite > med.getQuantiteStock()) {
                    throw new IllegalArgumentException(
                        String.format("Stock insuffisant pour %s (disponible : %d, demandé : %d).",
                            med.getNomMedicament(), med.getQuantiteStock(), nouvelleQuantite)
                    );
                }
                ligne.setQuantite(nouvelleQuantite);
                return;
            }
        }

        if (quantite > med.getQuantiteStock()) {
            throw new IllegalArgumentException(
                String.format("Stock insuffisant pour %s (disponible : %d, demandé : %d).",
                    med.getNomMedicament(), med.getQuantiteStock(), quantite)
            );
        }
        lignes.add(new LignePanier(med, quantite));
    }

    public void retirerMedicament(int idMedicament) {
        lignes.removeIf(l -> l.getMedicament().getIdMedicament() == idMedicament);
    }

    public void vider() {
        lignes.clear();
    }

    public boolean estVide() {
        return lignes.isEmpty();
    }

    public List<LignePanier> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    /**
     * Donnée calculée montant_total_vente : somme des sous-totaux.
     */
    public double getMontantTotal() {
        double total = 0;
        for (LignePanier ligne : lignes) {
            total += ligne.getSousTotal();
        }
        return total;
    }
}
