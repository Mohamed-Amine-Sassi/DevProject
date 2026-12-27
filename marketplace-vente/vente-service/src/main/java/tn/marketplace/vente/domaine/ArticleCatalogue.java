package tn.marketplace.vente.domaine;

/** Ce que le contexte Vente a besoin de savoir d'un produit, et rien de plus. */
public record ArticleCatalogue(Long produitId, String nom, Montant prixConseille) {
}
