package tn.marketplace.vente.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.marketplace.vente.application.Bilan;
import tn.marketplace.vente.application.VenteService;
import tn.marketplace.vente.application.VenteService.ArticleDemande;
import tn.marketplace.vente.domaine.Adresse;
import tn.marketplace.vente.domaine.StatutVente;
import tn.marketplace.vente.domaine.Vente;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ventes")
public class VenteController {

    /** id est facultatif : choisi par l'appelant, il rend la demande rejouable sans doublon. */
    public record NouvelleVente(UUID id, Long vendeurId, Long clientId, Adresse adresse, List<ArticleDemande> articles) {
    }

    public record LigneVue(Long offreId, Long produitId, String nom, BigDecimal prixUnitaire, int quantite) {
    }

    public record VenteVue(UUID id, Long vendeurId, Long clientId, StatutVente statut, String motifAnnulation,
                           BigDecimal total, BigDecimal commission, BigDecimal gain, Adresse adresse,
                           Instant dateCreation, List<LigneVue> lignes) {
        static VenteVue de(Vente v) {
            return new VenteVue(v.getId(), v.getVendeurId(), v.getClientId(), v.getStatut(), v.getMotifAnnulation(),
                    v.getTotal().valeur(), v.getCommission().valeur(), v.gainVendeur().valeur(), v.getAdresse(),
                    v.getDateCreation(), v.getLignes().stream()
                    .map(l -> new LigneVue(l.getOffreId(), l.getProduitId(), l.getNomProduit(),
                            l.getPrixUnitaire().valeur(), l.getQuantite())).toList());
        }
    }

    private final VenteService ventes;

    public VenteController(VenteService ventes) {
        this.ventes = ventes;
    }

    /** 202 Accepted : la vente est enregistrée, mais la Saga continue en arrière-plan. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public VenteVue enregistrer(@RequestBody NouvelleVente n) {
        return VenteVue.de(ventes.enregistrer(n.id(), n.vendeurId(), n.clientId(), n.adresse(), n.articles()));
    }

    @GetMapping("/{id}")
    public VenteVue trouver(@PathVariable("id") UUID id) {
        return VenteVue.de(ventes.trouver(id));
    }

    @GetMapping
    public List<VenteVue> duVendeur(@RequestParam("vendeurId") Long vendeurId) {
        return ventes.duVendeur(vendeurId).stream().map(VenteVue::de).toList();
    }

    @GetMapping("/bilan")
    public Bilan bilan(@RequestParam("vendeurId") Long vendeurId) {
        return ventes.bilan(vendeurId);
    }

    @PostMapping("/{id}/annulation")
    public VenteVue annuler(@PathVariable("id") UUID id) {
        return VenteVue.de(ventes.annulerParVendeur(id));
    }
}
