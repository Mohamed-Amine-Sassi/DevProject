package tn.marketplace.vente.domaine;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate Root du Core Domain. Elle protège son cycle de vie :
 * EN_ATTENTE -> STOCK_RESERVE -> CONCLUE, avec ANNULEE comme issue d'échec.
 *
 * Les méthodes appelées par la Saga renvoient false quand l'événement est un doublon ou arrive
 * trop tard : elles sont idempotentes, car Kafka peut livrer deux fois le même message.
 */
@Entity
@Table(name = "vente")
public class Vente {

    @Id
    private UUID id;
    @Version
    private Long version;
    private Long vendeurId;
    private Long clientId;
    @Embedded
    private Adresse adresse;
    @Embedded
    @AttributeOverride(name = "valeur", column = @Column(name = "total", precision = 12, scale = 3))
    private Montant total;
    /** Part de la marketplace, figée à la création : changer le taux ne modifie pas les ventes passées. */
    @Embedded
    @AttributeOverride(name = "valeur", column = @Column(name = "commission", precision = 12, scale = 3))
    private Montant commission;
    @Enumerated(EnumType.STRING)
    private StatutVente statut;
    private String motifAnnulation;
    private Instant dateCreation;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "vente_id", nullable = false)
    @OrderBy("id")
    private List<LigneVente> lignes = new ArrayList<>();

    protected Vente() {
    }

    /** Un article demandé : le prix vient de l'offre, jamais du navigateur. */
    public record Article(Offre offre, int quantite) {
    }

    /** Factory : la seule façon de créer une vente, donc toujours valide. */
    public static Vente enregistrer(UUID id, Long vendeurId, Long clientId, Adresse adresse,
                                    List<Article> articles, int tauxCommission) {
        if (vendeurId == null || clientId == null) {
            throw new RegleMetierException("Le vendeur et le client sont obligatoires");
        }
        if (adresse == null) {
            throw new RegleMetierException("L'adresse de livraison est obligatoire");
        }
        if (articles.isEmpty()) {
            throw new RegleMetierException("Une vente contient au moins un article");
        }
        Vente v = new Vente();
        v.id = id;
        v.vendeurId = vendeurId;
        v.clientId = clientId;
        v.adresse = adresse;
        articles.forEach(a -> v.ajouter(a.offre(), a.quantite()));
        v.total = v.lignes.stream().map(LigneVente::sousTotal).reduce(Montant.ZERO, Montant::plus);
        v.commission = v.total.pourcent(tauxCommission);
        v.statut = StatutVente.EN_ATTENTE;
        v.dateCreation = Instant.now();
        return v;
    }

    private void ajouter(Offre offre, int quantite) {
        if (!offre.getVendeurId().equals(vendeurId)) {
            throw new RegleMetierException("« " + offre.getNomProduit() + " » appartient à un autre vendeur");
        }
        offre.verifierEnLigne();
        if (lignes.stream().anyMatch(l -> l.getOffreId().equals(offre.getId()))) {
            throw new RegleMetierException("« " + offre.getNomProduit() + " » figure deux fois dans la vente");
        }
        lignes.add(new LigneVente(offre, quantite));
    }

    public boolean marquerStockReserve() {
        if (statut != StatutVente.EN_ATTENTE) {
            return false;
        }
        statut = StatutVente.STOCK_RESERVE;
        return true;
    }

    /**
     * Accepte aussi EN_ATTENTE : stock-reserve et paiement-effectue sont deux topics différents,
     * le second peut donc être lu avant le premier.
     */
    public boolean conclure() {
        if (!sagaEnCours()) {
            return false;
        }
        statut = StatutVente.CONCLUE;
        return true;
    }

    /** Échec d'une étape de la Saga (stock insuffisant ou paiement refusé). */
    public boolean echouer(String motif) {
        if (!sagaEnCours()) {
            return false;
        }
        statut = StatutVente.ANNULEE;
        motifAnnulation = motif;
        return true;
    }

    /** Annulation demandée par le vendeur : seulement quand la Saga est terminée avec succès. */
    public void annulerParVendeur() {
        if (sagaEnCours()) {
            throw new RegleMetierException("Vente en cours de traitement : réessayez dans un instant");
        }
        if (statut == StatutVente.ANNULEE) {
            throw new RegleMetierException("La vente est déjà annulée");
        }
        statut = StatutVente.ANNULEE;
        motifAnnulation = "Annulée par le vendeur";
    }

    /** Ce que le vendeur reçoit, commission déduite. */
    public Montant gainVendeur() {
        return total.moins(commission);
    }

    private boolean sagaEnCours() {
        return statut == StatutVente.EN_ATTENTE || statut == StatutVente.STOCK_RESERVE;
    }

    public UUID getId() { return id; }
    public Long getVendeurId() { return vendeurId; }
    public Long getClientId() { return clientId; }
    public Adresse getAdresse() { return adresse; }
    public Montant getTotal() { return total; }
    public Montant getCommission() { return commission; }
    public StatutVente getStatut() { return statut; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public Instant getDateCreation() { return dateCreation; }
    public List<LigneVente> getLignes() { return Collections.unmodifiableList(lignes); }
}
