package tn.marketplace.vente.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.marketplace.vente.application.Evenements.VenteAnnulee;
import tn.marketplace.vente.application.Evenements.VenteConclue;
import tn.marketplace.vente.application.Evenements.VenteCreee;
import tn.marketplace.vente.domaine.*;
import tn.marketplace.vente.infrastructure.Outbox;

import java.util.List;
import java.util.UUID;

/** Cas d'utilisation de la vente. Chaque méthode est UNE transaction locale de la Saga. */
@Service
@Transactional
public class VenteService {

    /** Un article demandé par l'API : l'offre et la quantité, mais pas le prix. */
    public record ArticleDemande(Long offreId, int quantite) {
    }

    private final OffreRepository offres;
    private final VenteRepository ventes;
    private final Outbox outbox;
    private final int tauxCommission;

    public VenteService(OffreRepository offres, VenteRepository ventes, Outbox outbox,
                        @Value("${vente.commission}") int tauxCommission) {
        this.offres = offres;
        this.ventes = ventes;
        this.outbox = outbox;
        this.tauxCommission = tauxCommission;
    }

    /**
     * T1 : vente créée + événement dans l'Outbox, dans le même commit SQL.
     * L'appelant peut choisir l'identifiant : renvoyer la même demande ne crée pas une seconde vente.
     */
    public Vente enregistrer(UUID id, Long vendeurId, Long clientId, Adresse adresse, List<ArticleDemande> demandes) {
        Vente existante = id == null ? null : ventes.findById(id).orElse(null);
        if (existante != null) {
            return existante;
        }
        List<Vente.Article> articles = demandes == null ? List.of() : demandes.stream()
                .map(d -> new Vente.Article(offre(d.offreId()), d.quantite())).toList();
        Vente vente = ventes.save(Vente.enregistrer(id == null ? UUID.randomUUID() : id,
                vendeurId, clientId, adresse, articles, tauxCommission));
        outbox.enregistrer(Topics.VENTE_CREEE, vente.getId(), VenteCreee.de(vente));
        return vente;
    }

    public void stockReserve(UUID id) {
        trouver(id).marquerStockReserve();
    }

    /** Dernière étape de la Saga : le client a payé. */
    public void paiementEffectue(UUID id) {
        Vente vente = trouver(id);
        if (vente.conclure()) {
            outbox.enregistrer(Topics.VENTE_CONCLUE, id, VenteConclue.de(vente));
        }
    }

    /** Une étape a échoué : on annule et on prévient les autres services, qui compensent. */
    public void etapeEchouee(UUID id, String motif) {
        Vente vente = trouver(id);
        if (vente.echouer(motif)) {
            outbox.enregistrer(Topics.VENTE_ANNULEE, id, VenteAnnulee.de(vente));
        }
    }

    public Vente annulerParVendeur(UUID id) {
        Vente vente = trouver(id);
        vente.annulerParVendeur();
        outbox.enregistrer(Topics.VENTE_ANNULEE, id, VenteAnnulee.de(vente));
        return vente;
    }

    @Transactional(readOnly = true)
    public Vente trouver(UUID id) {
        return ventes.findById(id).orElseThrow(() -> new IntrouvableException("Vente introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Vente> duVendeur(Long vendeurId) {
        return ventes.findByVendeurIdOrderByDateCreationDesc(vendeurId);
    }

    @Transactional(readOnly = true)
    public Bilan bilan(Long vendeurId) {
        return Bilan.de(ventes.findByVendeurIdAndStatut(vendeurId, StatutVente.CONCLUE), tauxCommission);
    }

    private Offre offre(Long offreId) {
        if (offreId == null) {
            throw new RegleMetierException("Chaque article doit désigner une offre");
        }
        return offres.findById(offreId)
                .orElseThrow(() -> new IntrouvableException("Offre introuvable : " + offreId));
    }
}
