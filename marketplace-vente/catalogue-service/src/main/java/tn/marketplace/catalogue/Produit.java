package tn.marketplace.catalogue;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "produit")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Deux réservations simultanées du même produit : la seconde échoue, puis Kafka la rejoue. */
    @Version
    private Long version;
    private String nom;
    @Column(precision = 12, scale = 3)
    private BigDecimal prix;
    private int stock;

    protected Produit() {
    }

    public Produit(String nom, String prix, int stock) {
        this.nom = nom;
        this.prix = new BigDecimal(prix);
        this.stock = stock;
    }

    void retirer(int quantite) { stock -= quantite; }
    void remettre(int quantite) { stock += quantite; }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public BigDecimal getPrix() { return prix; }
    public int getStock() { return stock; }
}
