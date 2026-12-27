package tn.marketplace.paiement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
class SagaListener {

    record StockReserve(UUID venteId, Long clientId, BigDecimal montant) {
    }

    record VenteAnnulee(UUID venteId) {
    }

    record PaiementEffectue(UUID venteId) {
    }

    record PaiementRefuse(UUID venteId, String motif) {
    }

    private final PaiementService paiements;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    SagaListener(PaiementService paiements, KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.paiements = paiements;
        this.kafka = kafka;
        this.json = json;
    }

    @KafkaListener(topics = "stock-reserve")
    void surStockReserve(StockReserve e) throws Exception {
        Paiement p = paiements.debiter(e.venteId(), e.clientId(), e.montant());
        switch (p.getStatut()) {
            case EFFECTUE -> publier("paiement-effectue", e.venteId(), new PaiementEffectue(e.venteId()));
            case REFUSE -> publier("paiement-refuse", e.venteId(),
                    new PaiementRefuse(e.venteId(), "Paiement refusé par la banque"));
            case REMBOURSE -> { /* doublon tardif : rien à faire */ }
        }
    }

    @KafkaListener(topics = "vente-annulee")
    void surVenteAnnulee(VenteAnnulee e) {
        paiements.rembourser(e.venteId());
    }

    private void publier(String topic, UUID cle, Object evenement) throws Exception {
        kafka.send(topic, cle.toString(), json.writeValueAsString(evenement)).get();
    }
}
