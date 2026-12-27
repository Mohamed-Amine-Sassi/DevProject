package tn.marketplace.vente.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJsonMessageConverter;
import org.springframework.util.backoff.FixedBackOff;
import org.apache.kafka.clients.admin.NewTopic;
import tn.marketplace.vente.application.Topics;

import java.util.stream.Stream;

@Configuration
class KafkaConfig {

    /** Topics utilisés par ce service, créés au démarrage s'ils n'existent pas. */
    @Bean
    NewTopics topics() {
        return new NewTopics(Stream.of(
                Topics.VENTE_CREEE, Topics.VENTE_CONCLUE, Topics.VENTE_ANNULEE,
                Topics.STOCK_RESERVE, Topics.STOCK_INSUFFISANT,
                Topics.PAIEMENT_EFFECTUE, Topics.PAIEMENT_REFUSE
        ).map(nom -> TopicBuilder.name(nom).partitions(3).replicas(1).build()).toArray(NewTopic[]::new));
    }

    /** Les messages sont du JSON ; le type cible est déduit du paramètre du @KafkaListener. */
    @Bean
    RecordMessageConverter convertisseurJson() {
        return new StringJsonMessageConverter();
    }

    /** 5 nouvelles tentatives espacées de 2 s, puis envoi dans le topic d'erreurs « nom-dlt ». */
    @Bean
    DefaultErrorHandler gestionErreurs(KafkaTemplate<String, String> kafka) {
        return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafka), new FixedBackOff(2000, 5));
    }
}
