package tn.marketplace.catalogue;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class StockService {

    private final ProduitRepository produits;
    private final ReservationRepository reservations;

    public StockService(ProduitRepository produits, ReservationRepository reservations) {
        this.produits = produits;
        this.reservations = reservations;
    }

    /** T2 : réserve tous les articles ou aucun. Un second appel renvoie le résultat déjà obtenu. */
    @Transactional
    public Reservation reserver(UUID venteId, Map<Long, Integer> quantites) {
        Reservation existante = reservations.findById(venteId).orElse(null);
        if (existante != null) {
            return existante;
        }
        List<Produit> trouves = produits.findAllById(quantites.keySet());
        if (trouves.size() < quantites.size()) {
            return reservations.save(Reservation.refusee(venteId, "Produit inexistant"));
        }
        for (Produit p : trouves) {
            if (p.getStock() < quantites.get(p.getId())) {
                return reservations.save(Reservation.refusee(venteId, "Stock insuffisant : " + p.getNom()));
            }
        }
        trouves.forEach(p -> p.retirer(quantites.get(p.getId())));
        return reservations.save(Reservation.acceptee(venteId, new TreeMap<>(quantites)));
    }

    /** C2 : compensation de T2. Sans effet si rien n'est réservé ou si c'est déjà libéré. */
    @Transactional
    public void liberer(UUID venteId) {
        reservations.findById(venteId)
                .filter(r -> r.getStatut() == Reservation.Statut.RESERVEE)
                .ifPresent(r -> {
                    produits.findAllById(r.getQuantites().keySet())
                            .forEach(p -> p.remettre(r.getQuantites().get(p.getId())));
                    r.liberer();
                });
    }
}
