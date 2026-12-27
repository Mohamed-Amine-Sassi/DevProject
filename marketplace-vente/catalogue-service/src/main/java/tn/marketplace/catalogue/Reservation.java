package tn.marketplace.catalogue;

import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Une réservation par vente : sa clé est l'identifiant de la vente (idempotence). */
@Entity
@Table(name = "reservation")
public class Reservation {

    public enum Statut {RESERVEE, REFUSEE, LIBEREE}

    @Id
    private UUID venteId;
    @Enumerated(EnumType.STRING)
    private Statut statut;
    private String motif;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservation_ligne")
    @MapKeyColumn(name = "produit_id")
    @Column(name = "quantite")
    private Map<Long, Integer> quantites = new LinkedHashMap<>();

    protected Reservation() {
    }

    static Reservation acceptee(UUID venteId, Map<Long, Integer> quantites) {
        Reservation r = new Reservation();
        r.venteId = venteId;
        r.statut = Statut.RESERVEE;
        r.quantites.putAll(quantites);
        return r;
    }

    static Reservation refusee(UUID venteId, String motif) {
        Reservation r = new Reservation();
        r.venteId = venteId;
        r.statut = Statut.REFUSEE;
        r.motif = motif;
        return r;
    }

    void liberer() { statut = Statut.LIBEREE; }

    public UUID getVenteId() { return venteId; }
    public Statut getStatut() { return statut; }
    public String getMotif() { return motif; }
    public Map<Long, Integer> getQuantites() { return quantites; }
}
