package tn.marketplace.catalogue;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
class ProduitController {

    private final ProduitRepository produits;

    ProduitController(ProduitRepository produits) {
        this.produits = produits;
    }

    @GetMapping
    List<Produit> tous() {
        return produits.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    Produit parId(@PathVariable("id") Long id) {
        return produits.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
