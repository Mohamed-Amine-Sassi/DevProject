package tn.marketplace.vente.domaine;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Aggregate Root : un produit du Catalogue mis en vente par un vendeur, à son propre prix.
 * Invariants : prix entre 0,001 et 100 000 DT, remise de 50 % au plus, une offre retirée ne se vend
 * pas, et une seule offre par vendeur et par produit (contrainte d'unicité en base).
 */
@Entity
@Table(name = "offre", uniqueConstraints = @UniqueConstraint(columnNames = {"vendeurId", "produitId"}))
public class Offre {

    static final Montant PRIX_MAX = new Montant(new BigDecimal("100000"));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Verrou optimiste : deux modifications simultanées de la même offre ne passent pas toutes les deux. */
    @Version
    private Long version;
    private Long vendeurId;
    private Long produitId;
    private String nomProduit;
    @Embedded
    @AttributeOverride(name = "valeur", column = @Column(name = "prix", precision = 12, scale = 3))
    private Montant prix;
    @Embedded
    @AttributeOverride(name = "pourcentage", column = @Column(name = "remise"))
    private Remise remise;
    @Enumerated(EnumType.STRING)
    private StatutOffre statut;

    protected Offre() {
    }

    public Offre(Long vendeurId, ArticleCatalogue article, Montant prix) {
        this.vendeurId = vendeurId;
        this.produitId = article.produitId();
        this.nomProduit = article.nom();
        mettreEnLigne(prix);
    }

    /** Une offre retirée revient en ligne avec un nouveau prix, sans remise. */
    public void remettreEnLigne(Montant prix) {
        if (statut == StatutOffre.EN_LIGNE) {
            throw new RegleMetierException("« " + nomProduit + " » est déjà en vente");
        }
        mettreEnLigne(prix);
    }

    public void changerPrix(Montant prix, Remise remise) {
        verifierEnLigne();
        verifierPrix(prix);
        this.prix = prix;
        this.remise = remise;
    }

    public void retirer() {
        verifierEnLigne();
        statut = StatutOffre.RETIREE;
    }

    /** Prix réellement payé par le client, remise déduite. */
    public Montant prixDeVente() {
        return remise.appliquer(prix);
    }

    void verifierEnLigne() {
        if (statut != StatutOffre.EN_LIGNE) {
            throw new RegleMetierException("« " + nomProduit + " » n'est plus en vente");
        }
    }

    private void mettreEnLigne(Montant prix) {
        verifierPrix(prix);
        this.prix = prix;
        this.remise = Remise.AUCUNE;
        this.statut = StatutOffre.EN_LIGNE;
    }

    private static void verifierPrix(Montant prix) {
        if (prix.valeur().signum() == 0 || prix.valeur().compareTo(PRIX_MAX.valeur()) > 0) {
            throw new RegleMetierException("Le prix doit être compris entre 0,001 et 100 000 DT");
        }
    }

    public Long getId() { return id; }
    public Long getVendeurId() { return vendeurId; }
    public Long getProduitId() { return produitId; }
    public String getNomProduit() { return nomProduit; }
    public Montant getPrix() { return prix; }
    public Remise getRemise() { return remise; }
    public StatutOffre getStatut() { return statut; }
}
