package tn.marketplace.paiement;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/paiements")
class PaiementController {

    private final PaiementRepository paiements;

    PaiementController(PaiementRepository paiements) {
        this.paiements = paiements;
    }

    @GetMapping("/{venteId}")
    Paiement parVente(@PathVariable("venteId") UUID venteId) {
        return paiements.findById(venteId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
