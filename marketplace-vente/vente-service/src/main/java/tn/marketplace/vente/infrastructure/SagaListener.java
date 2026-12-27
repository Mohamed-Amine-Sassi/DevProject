package tn.marketplace.vente.infrastructure;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tn.marketplace.vente.application.VenteService;
import tn.marketplace.vente.application.Evenements.PaiementEffectue;
import tn.marketplace.vente.application.Evenements.PaiementRefuse;
import tn.marketplace.vente.application.Evenements.StockInsuffisant;
import tn.marketplace.vente.application.Evenements.StockReserve;
import tn.marketplace.vente.application.Topics;

/** Chorégraphie : Vente réagit aux résultats publiés par Catalogue et Paiement. */
@Component
class SagaListener {

    private final VenteService ventes;

    SagaListener(VenteService ventes) {
        this.ventes = ventes;
    }

    @KafkaListener(topics = Topics.STOCK_RESERVE)
    void surStockReserve(StockReserve e) {
        ventes.stockReserve(e.venteId());
    }

    @KafkaListener(topics = Topics.STOCK_INSUFFISANT)
    void surStockInsuffisant(StockInsuffisant e) {
        ventes.etapeEchouee(e.venteId(), e.motif());
    }

    @KafkaListener(topics = Topics.PAIEMENT_EFFECTUE)
    void surPaiementEffectue(PaiementEffectue e) {
        ventes.paiementEffectue(e.venteId());
    }

    @KafkaListener(topics = Topics.PAIEMENT_REFUSE)
    void surPaiementRefuse(PaiementRefuse e) {
        ventes.etapeEchouee(e.venteId(), e.motif());
    }
}
