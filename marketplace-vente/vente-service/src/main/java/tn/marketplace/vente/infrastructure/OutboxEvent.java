package tn.marketplace.vente.infrastructure;

import jakarta.persistence.*;

import java.time.Instant;

/** Événement en attente de publication vers Kafka. */
@Entity
@Table(name = "outbox")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String topic;
    private String cle;
    @Column(columnDefinition = "text")
    private String contenu;
    private Instant dateCreation;
    private Instant datePublication;

    protected OutboxEvent() {
    }

    OutboxEvent(String topic, String cle, String contenu) {
        this.topic = topic;
        this.cle = cle;
        this.contenu = contenu;
        this.dateCreation = Instant.now();
    }

    void marquerPublie() {
        this.datePublication = Instant.now();
    }

    public Long getId() { return id; }
    public String getTopic() { return topic; }
    public String getCle() { return cle; }
    public String getContenu() { return contenu; }
}
