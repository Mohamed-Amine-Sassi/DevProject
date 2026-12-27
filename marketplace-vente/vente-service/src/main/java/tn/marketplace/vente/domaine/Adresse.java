package tn.marketplace.vente.domaine;

import jakarta.persistence.Embeddable;

/** Value Object : adresse de livraison du client. */
@Embeddable
public record Adresse(String rue, String ville, String codePostal) {

    public Adresse {
        if (vide(rue) || vide(ville) || vide(codePostal)) {
            throw new RegleMetierException("L'adresse de livraison doit être complète");
        }
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }
}
