package tn.marketplace.vente.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.marketplace.vente.domaine.*;
import tn.marketplace.vente.infrastructure.CatalogueClient;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OffreService {

    private final OffreRepository offres;
    private final CatalogueClient catalogue;

    public OffreService(OffreRepository offres, CatalogueClient catalogue) {
        this.offres = offres;
        this.catalogue = catalogue;
    }

    public List<Offre> enLigne(Long vendeurId) {
        return offres.findByVendeurIdAndStatutOrderById(vendeurId, StatutOffre.EN_LIGNE);
    }

    /**
     * Le Catalogue confirme que le produit existe et donne son nom ; sans prix du vendeur, son prix
     * conseillé s'applique. L'appel HTTP est fait avant d'ouvrir la transaction (save en ouvre une)
     * pour ne pas retenir de connexion SQL.
     */
    public Offre publier(Long vendeurId, Long produitId, BigDecimal prixDemande) {
        ArticleCatalogue article = catalogue.trouver(produitId);
        Montant prix = prixDemande == null ? article.prixConseille() : new Montant(prixDemande);
        Offre offre = offres.findByVendeurIdAndProduitId(vendeurId, produitId).orElse(null);
        if (offre == null) {
            offre = new Offre(vendeurId, article, prix);
        } else {
            offre.remettreEnLigne(prix);
        }
        return offres.save(offre);
    }

    @Transactional
    public Offre changerPrix(Long vendeurId, Long offreId, BigDecimal prix, int remise) {
        Offre offre = trouver(vendeurId, offreId);
        offre.changerPrix(new Montant(prix), new Remise(remise));
        return offre;
    }

    @Transactional
    public Offre retirer(Long vendeurId, Long offreId) {
        Offre offre = trouver(vendeurId, offreId);
        offre.retirer();
        return offre;
    }

    private Offre trouver(Long vendeurId, Long offreId) {
        return offres.findByIdAndVendeurId(offreId, vendeurId)
                .orElseThrow(() -> new IntrouvableException("Offre introuvable : " + offreId));
    }
}
