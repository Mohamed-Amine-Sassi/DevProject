package tn.marketplace.vente.application;

import tn.marketplace.vente.domaine.Montant;
import tn.marketplace.vente.domaine.Vente;

import java.math.BigDecimal;
import java.util.List;

/** Read Model : les chiffres d'un vendeur, calculés sur ses ventes conclues. */
public record Bilan(int ventesConclues, BigDecimal chiffreAffaires, BigDecimal commission,
                    BigDecimal gain, int tauxCommission) {

    static Bilan de(List<Vente> conclues, int tauxCommission) {
        Montant total = conclues.stream().map(Vente::getTotal).reduce(Montant.ZERO, Montant::plus);
        Montant commission = conclues.stream().map(Vente::getCommission).reduce(Montant.ZERO, Montant::plus);
        return new Bilan(conclues.size(), total.valeur(), commission.valeur(),
                total.moins(commission).valeur(), tauxCommission);
    }
}
