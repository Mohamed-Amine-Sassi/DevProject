package tn.marketplace.vente.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findTop50ByDatePublicationIsNullOrderById();
}
