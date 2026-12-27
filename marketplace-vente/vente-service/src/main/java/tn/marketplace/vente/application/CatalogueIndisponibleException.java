package tn.marketplace.vente.application;

public class CatalogueIndisponibleException extends RuntimeException {
    public CatalogueIndisponibleException(Throwable cause) {
        super("Service Catalogue indisponible", cause);
    }
}
