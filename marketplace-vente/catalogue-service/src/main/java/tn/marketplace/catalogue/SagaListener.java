package tn.marketplace.catalogue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tn.marketplace.catalogue.Evenements.*;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Le résultat est publié après le commit SQL. Si le service tombe entre les deux, Kafka relivre
 * vente-creee : la réservation existe déjà et le même résultat est simplement republié.
 */
@Component
class SagaListener {

    private final StockService stock;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    SagaListener(StockService stock, KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.stock = stock;
        this.kafka = kafka;
        this.json = json;
    }

    @KafkaListener(topics = "vente-creee")
    void surVenteCreee(VenteCreee e) throws Exception {
        Reservation r = stock.reserver(e.venteId(),
                e.lignes().stream().collect(Collectors.toMap(Ligne::produitId, Ligne::quantite)));
        switch (r.getStatut()) {
            case RESERVEE -> publier("stock-reserve", e.venteId(),
                    new StockReserve(e.venteId(), e.clientId(), e.montant()));
            case REFUSEE -> publier("stock-insuffisant", e.venteId(),
                    new StockInsuffisant(e.venteId(), r.getMotif()));
            case LIBEREE -> { /* doublon tardif d'une vente déjà annulée : rien à faire */ }
        }
    }

    @KafkaListener(topics = "vente-annulee")
    void surVenteAnnulee(VenteAnnulee e) {
        stock.liberer(e.venteId());
    }

    private void publier(String topic, UUID cle, Object evenement) throws Exception {
        kafka.send(topic, cle.toString(), json.writeValueAsString(evenement)).get();
    }
}
