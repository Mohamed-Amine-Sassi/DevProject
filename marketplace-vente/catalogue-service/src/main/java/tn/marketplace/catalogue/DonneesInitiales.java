package tn.marketplace.catalogue;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class DonneesInitiales implements CommandLineRunner {

    private final ProduitRepository produits;

    DonneesInitiales(ProduitRepository produits) {
        this.produits = produits;
    }

    @Override
    public void run(String... args) {
        if (produits.count() == 0) {
            produits.saveAll(List.of(
                    new Produit("Casque audio sans fil", "299.000", 20),
                    new Produit("Clavier mécanique", "185.000", 15),
                    new Produit("Écran 27 pouces 4K", "1190.000", 10),
                    new Produit("Souris ergonomique", "110.000", 30),
                    new Produit("Édition limitée (stock faible)", "75.000", 2)));
        }
    }
}
