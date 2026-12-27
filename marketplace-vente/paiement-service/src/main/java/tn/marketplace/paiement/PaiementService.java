package tn.marketplace.paiement;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaiementService {

    private final PaiementRepository paiements;
    private final BigDecimal plafond;

    public PaiementService(PaiementRepository paiements, @Value("${paiement.plafond}") BigDecimal plafond) {
        this.paiements = paiements;
        this.plafond = plafond;
    }

    /** T3 : débite le client (simulation). Un second appel renvoie le résultat déjà obtenu. */
    @Transactional
    public Paiement debiter(UUID venteId, Long clientId, BigDecimal montant) {
        return paiements.findById(venteId).orElseGet(() -> paiements.save(
                new Paiement(venteId, clientId, montant,
                        montant.compareTo(plafond) > 0 ? Paiement.Statut.REFUSE : Paiement.Statut.EFFECTUE)));
    }

    /** C3 : compensation de T3. Sans effet si le client n'a pas été débité. */
    @Transactional
    public void rembourser(UUID venteId) {
        paiements.findById(venteId)
                .filter(p -> p.getStatut() == Paiement.Statut.EFFECTUE)
                .ifPresent(Paiement::rembourser);
    }
}
