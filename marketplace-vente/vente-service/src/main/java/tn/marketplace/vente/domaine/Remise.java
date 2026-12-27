package tn.marketplace.vente.domaine;

import jakarta.persistence.Embeddable;

/** Value Object : réduction accordée par le vendeur, de 0 à 50 %. */
@Embeddable
public record Remise(int pourcentage) {

    static final int MAX = 50;
    public static final Remise AUCUNE = new Remise(0);

    public Remise {
        if (pourcentage < 0 || pourcentage > MAX) {
            throw new RegleMetierException("La remise doit être comprise entre 0 et " + MAX + " %");
        }
    }

    public Montant appliquer(Montant prix) {
        return prix.moins(prix.pourcent(pourcentage));
    }
}
