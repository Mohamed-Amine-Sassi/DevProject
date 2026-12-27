package tn.marketplace.vente.application;

import tn.marketplace.vente.domaine.Vente;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Messages échangés sur Kafka (Published Language) : ce sont des contrats avec les autres équipes. */
public final class Evenements {

    private Evenements() {
    }

    // --- Publiés par Vente ---
    public record Ligne(Long produitId, int quantite) {
    }

    public record VenteCreee(UUID venteId, Long clientId, BigDecimal montant, List<Ligne> lignes) {
        public static VenteCreee de(Vente v) {
            return new VenteCreee(v.getId(), v.getClientId(), v.getTotal().valeur(),
                    v.getLignes().stream().map(l -> new Ligne(l.getProduitId(), l.getQuantite())).toList());
        }
    }

    public record VenteConclue(UUID venteId, Long vendeurId, Long clientId, BigDecimal montant, BigDecimal commission) {
        public static VenteConclue de(Vente v) {
            return new VenteConclue(v.getId(), v.getVendeurId(), v.getClientId(),
                    v.getTotal().valeur(), v.getCommission().valeur());
        }
    }

    public record VenteAnnulee(UUID venteId, Long clientId, String motif) {
        public static VenteAnnulee de(Vente v) {
            return new VenteAnnulee(v.getId(), v.getClientId(), v.getMotifAnnulation());
        }
    }

    // --- Reçus par Vente ---
    public record StockReserve(UUID venteId) {
    }

    public record StockInsuffisant(UUID venteId, String motif) {
    }

    public record PaiementEffectue(UUID venteId) {
    }

    public record PaiementRefuse(UUID venteId, String motif) {
    }
}
