package tn.marketplace.vente.domaine;

/** Une règle métier (un invariant) n'est pas respectée. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
