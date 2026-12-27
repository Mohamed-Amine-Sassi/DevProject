package tn.marketplace.vente.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Enregistre un événement à publier. À appeler dans la transaction qui modifie la vente. */
@Component
public class Outbox {

    private final OutboxRepository outbox;
    private final ObjectMapper json;

    public Outbox(OutboxRepository outbox, ObjectMapper json) {
        this.outbox = outbox;
        this.json = json;
    }

    public void enregistrer(String topic, UUID venteId, Object evenement) {
        try {
            outbox.save(new OutboxEvent(topic, venteId.toString(), json.writeValueAsString(evenement)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Événement non sérialisable : " + topic, e);
        }
    }
}
