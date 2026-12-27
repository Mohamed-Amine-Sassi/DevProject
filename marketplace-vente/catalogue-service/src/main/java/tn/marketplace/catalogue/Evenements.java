package tn.marketplace.catalogue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

final class Evenements {
    private Evenements() {
    }

    record Ligne(Long produitId, int quantite) {
    }

    record VenteCreee(UUID venteId, Long clientId, BigDecimal montant, List<Ligne> lignes) {
    }

    record VenteAnnulee(UUID venteId) {
    }

    /** Transporte aussi le client et le montant, dont le service Paiement a besoin. */
    record StockReserve(UUID venteId, Long clientId, BigDecimal montant) {
    }

    record StockInsuffisant(UUID venteId, String motif) {
    }
}
