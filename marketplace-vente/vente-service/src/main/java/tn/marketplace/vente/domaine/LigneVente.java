package tn.marketplace.vente.domaine;

import jakarta.persistence.*;

/** Entity interne à l'agrégat Vente. Le nom et le prix sont figés au moment de la vente. */
@Entity
@Table(name = "ligne_vente")
public class LigneVente {

    static final int QUANTITE_MAX = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long offreId;
    private Long produitId;
    private String nomProduit;
    @Embedded
    @AttributeOverride(name = "valeur", column = @Column(name = "prix_unitaire", precision = 12, scale = 3))
    private Montant prixUnitaire;
    private int quantite;

    protected LigneVente() {
    }

    LigneVente(Offre offre, int quantite) {
        if (quantite < 1 || quantite > QUANTITE_MAX) {
            throw new RegleMetierException("La quantité doit être comprise entre 1 et " + QUANTITE_MAX);
        }
        this.offreId = offre.getId();
        this.produitId = offre.getProduitId();
        this.nomProduit = offre.getNomProduit();
        this.prixUnitaire = offre.prixDeVente();
        this.quantite = quantite;
    }

    Montant sousTotal() {
        return prixUnitaire.fois(quantite);
    }

    public Long getOffreId() { return offreId; }
    public Long getProduitId() { return produitId; }
    public String getNomProduit() { return nomProduit; }
    public Montant getPrixUnitaire() { return prixUnitaire; }
    public int getQuantite() { return quantite; }
}
