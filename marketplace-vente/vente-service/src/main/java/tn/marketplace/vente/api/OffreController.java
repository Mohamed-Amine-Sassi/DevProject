package tn.marketplace.vente.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.marketplace.vente.application.OffreService;
import tn.marketplace.vente.domaine.Offre;
import tn.marketplace.vente.domaine.StatutOffre;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vendeurs/{vendeurId}/offres")
public class OffreController {

    /** Sans prix, l'offre prend le prix conseillé du Catalogue. */
    public record NouvelleOffre(long produitId, BigDecimal prix) {
    }

    public record ChangementPrix(BigDecimal prix, int remise) {
    }

    public record OffreVue(Long id, Long vendeurId, Long produitId, String nom, BigDecimal prix, int remise,
                           BigDecimal prixDeVente, StatutOffre statut) {
        static OffreVue de(Offre o) {
            return new OffreVue(o.getId(), o.getVendeurId(), o.getProduitId(), o.getNomProduit(),
                    o.getPrix().valeur(), o.getRemise().pourcentage(), o.prixDeVente().valeur(), o.getStatut());
        }
    }

    private final OffreService offres;

    public OffreController(OffreService offres) {
        this.offres = offres;
    }

    @GetMapping
    public List<OffreVue> enLigne(@PathVariable("vendeurId") Long vendeurId) {
        return offres.enLigne(vendeurId).stream().map(OffreVue::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OffreVue publier(@PathVariable("vendeurId") Long vendeurId, @RequestBody NouvelleOffre o) {
        return OffreVue.de(offres.publier(vendeurId, o.produitId(), o.prix()));
    }

    @PutMapping("/{offreId}")
    public OffreVue changerPrix(@PathVariable("vendeurId") Long vendeurId,
                                @PathVariable("offreId") Long offreId,
                                @RequestBody ChangementPrix c) {
        return OffreVue.de(offres.changerPrix(vendeurId, offreId, c.prix(), c.remise()));
    }

    @DeleteMapping("/{offreId}")
    public OffreVue retirer(@PathVariable("vendeurId") Long vendeurId, @PathVariable("offreId") Long offreId) {
        return OffreVue.de(offres.retirer(vendeurId, offreId));
    }
}
