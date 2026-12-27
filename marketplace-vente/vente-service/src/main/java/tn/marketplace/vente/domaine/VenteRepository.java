package tn.marketplace.vente.domaine;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VenteRepository extends JpaRepository<Vente, UUID> {
    List<Vente> findByVendeurIdOrderByDateCreationDesc(Long vendeurId);

    List<Vente> findByVendeurIdAndStatut(Long vendeurId, StatutVente statut);
}
