package tn.marketplace.paiement;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

/** Un paiement par vente : la clé primaire empêche de débiter deux fois. */
@Entity
@Table(name = "paiement")
public class Paiement {

    public enum Statut {EFFECTUE, REFUSE, REMBOURSE}

    @Id
    private UUID venteId;
    private Long clientId;
    @Column(precision = 12, scale = 3)
    private BigDecimal montant;
    @Enumerated(EnumType.STRING)
    private Statut statut;

    protected Paiement() {
    }

    Paiement(UUID venteId, Long clientId, BigDecimal montant, Statut statut) {
        this.venteId = venteId;
        this.clientId = clientId;
        this.montant = montant;
        this.statut = statut;
    }

    void rembourser() { statut = Statut.REMBOURSE; }

    public UUID getVenteId() { return venteId; }
    public Long getClientId() { return clientId; }
    public BigDecimal getMontant() { return montant; }
    public Statut getStatut() { return statut; }
}
