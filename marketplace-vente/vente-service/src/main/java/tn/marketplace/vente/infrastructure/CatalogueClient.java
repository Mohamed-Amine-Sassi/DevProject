package tn.marketplace.vente.infrastructure;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import tn.marketplace.vente.application.CatalogueIndisponibleException;
import tn.marketplace.vente.application.IntrouvableException;
import tn.marketplace.vente.domaine.ArticleCatalogue;
import tn.marketplace.vente.domaine.Montant;

import java.math.BigDecimal;
import java.time.Duration;

/** Anticorruption Layer : traduit le « Produit » du Catalogue en « ArticleCatalogue » de Vente. */
@Component
public class CatalogueClient {

    @Configuration
    static class Config {
        /** @LoadBalanced : « catalogue-service » est résolu par Eureka au lieu d'une adresse en dur. */
        @Bean
        @LoadBalanced
        WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }
    }

    /** Format JSON du service Catalogue ; il ne sort pas de cette classe. */
    private record ProduitJson(Long id, String nom, BigDecimal prix) {
    }

    private final WebClient client;

    public CatalogueClient(WebClient.Builder builder) {
        this.client = builder.baseUrl("http://catalogue-service").build();
    }

    /** block() est acceptable ici : Vente est une application Spring MVC, pas une chaîne réactive. */
    public ArticleCatalogue trouver(Long produitId) {
        try {
            ProduitJson p = client.get().uri("/api/produits/{id}", produitId)
                    .retrieve().bodyToMono(ProduitJson.class).block(Duration.ofSeconds(3));
            return new ArticleCatalogue(p.id(), p.nom(), new Montant(p.prix()));
        } catch (WebClientResponseException.NotFound e) {
            throw new IntrouvableException("Produit introuvable : " + produitId);
        } catch (WebClientException | IllegalStateException e) {
            // service en panne ou absent d'Eureka, ou délai de 3 s dépassé (IllegalStateException)
            throw new CatalogueIndisponibleException(e);
        }
    }
}
