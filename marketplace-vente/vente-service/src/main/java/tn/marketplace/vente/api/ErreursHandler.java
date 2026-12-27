package tn.marketplace.vente.api;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.marketplace.vente.application.CatalogueIndisponibleException;
import tn.marketplace.vente.application.IntrouvableException;
import tn.marketplace.vente.domaine.RegleMetierException;

/** Traduit les erreurs en codes HTTP. */
@RestControllerAdvice
class ErreursHandler {

    @ExceptionHandler(IntrouvableException.class)
    ProblemDetail introuvable(IntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    ProblemDetail regle(RegleMetierException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({ConcurrencyFailureException.class, DataIntegrityViolationException.class})
    ProblemDetail concurrence(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Modification simultanée : réessayez");
    }

    @ExceptionHandler(CatalogueIndisponibleException.class)
    ProblemDetail catalogueIndisponible(CatalogueIndisponibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    /** JSON illisible, ou Value Object refusé dès la lecture (une adresse incomplète par exemple). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail illisible(HttpMessageNotReadableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                e.getRootCause() instanceof RegleMetierException regle ? regle.getMessage() : "Requête JSON invalide");
    }
}
