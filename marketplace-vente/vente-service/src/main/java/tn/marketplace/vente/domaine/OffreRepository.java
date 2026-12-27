package tn.marketplace.vente.domaine;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OffreRepository extends JpaRepository<Offre, Long> {
    List<Offre> findByVendeurIdAndStatutOrderById(Long vendeurId, StatutOffre statut);

    Optional<Offre> findByVendeurIdAndProduitId(Long vendeurId, Long produitId);

    Optional<Offre> findByIdAndVendeurId(Long id, Long vendeurId);
}
