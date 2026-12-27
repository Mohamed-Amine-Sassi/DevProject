package tn.marketplace.vente.domaine;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Value Object : une valeur en dinars. Immuable, sans identité, comparé par sa valeur. */
@Embeddable
public record Montant(BigDecimal valeur) {

    public static final Montant ZERO = new Montant(BigDecimal.ZERO);

    public Montant {
        if (valeur == null || valeur.signum() < 0) {
            throw new RegleMetierException("Le montant est obligatoire et ne peut pas être négatif");
        }
        valeur = valeur.setScale(3, RoundingMode.HALF_UP); // 1 dinar = 1000 millimes
    }

    public Montant plus(Montant autre) {
        return new Montant(valeur.add(autre.valeur));
    }

    public Montant moins(Montant autre) {
        return new Montant(valeur.subtract(autre.valeur));
    }

    public Montant fois(int quantite) {
        return new Montant(valeur.multiply(BigDecimal.valueOf(quantite)));
    }

    public Montant pourcent(int taux) {
        return new Montant(valeur.multiply(BigDecimal.valueOf(taux)).movePointLeft(2));
    }
}
