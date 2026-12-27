package tn.marketplace.vente.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Relais par polling : lit la table outbox et publie vers Kafka.
 * En cas de panne entre l'envoi et le marquage, l'événement est renvoyé (livraison « au moins
 * une fois ») : c'est pourquoi tous les consommateurs sont idempotents.
 */
@Component
class OutboxRelais {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelais.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    OutboxRelais(OutboxRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 500)
    void publierEnAttente() {
        for (OutboxEvent e : outbox.findTop50ByDatePublicationIsNullOrderById()) {
            try {
                kafka.send(e.getTopic(), e.getCle(), e.getContenu()).get(10, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Kafka indisponible, l'événement {} sera renvoyé : {}", e.getId(), ex.getMessage());
                return; // on s'arrête ici pour conserver l'ordre des événements
            }
            e.marquerPublie();
            outbox.save(e);
            log.info("Publié sur {} : {}", e.getTopic(), e.getContenu());
        }
    }
}
