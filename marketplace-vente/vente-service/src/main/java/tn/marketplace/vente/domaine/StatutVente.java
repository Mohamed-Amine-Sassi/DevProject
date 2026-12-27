package tn.marketplace.vente.domaine;

public enum StatutVente {
    /** T1 validée : la vente existe, la Saga démarre. */
    EN_ATTENTE,
    /** T2 validée : le Catalogue a réservé les articles. */
    STOCK_RESERVE,
    /** T3 validée : le client a payé, la Saga est terminée. */
    CONCLUE,
    /** La Saga a échoué, ou le vendeur a annulé. */
    ANNULEE
}
