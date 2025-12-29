package com.commerce.produit.controller;

import com.commerce.common.dto.ProduitDTO;
import com.commerce.produit.service.ProduitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
public class ProduitController {
    private final ProduitService produitService;

    @GetMapping
    public ResponseEntity<List<ProduitDTO>> getAllProduits() {
        return ResponseEntity.ok(produitService.getAllProduits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProduitDTO> getProduitById(@PathVariable Long id) {
        Optional<ProduitDTO> produit = produitService.getProduitById(id);
        return produit.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProduitDTO> createProduit(@RequestBody ProduitDTO produit) {
        ProduitDTO created = produitService.saveProduit(produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProduitDTO> updateProduit(@PathVariable Long id, @RequestBody ProduitDTO produit) {
        produit.setId(id);
        return ResponseEntity.ok(produitService.saveProduit(produit));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduit(@PathVariable Long id) {
        produitService.deleteProduit(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/en-stock")
    public ResponseEntity<List<ProduitDTO>> getProduitsEnStock() {
        return ResponseEntity.ok(produitService.getProduitsEnStock());
    }

    @GetMapping("/stock-faible")
    public ResponseEntity<List<ProduitDTO>> getProduitsStockFaible(@RequestParam(defaultValue = "10") int seuil) {
        return ResponseEntity.ok(produitService.getProduitsStockFaible(seuil));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countProduits() {
        return ResponseEntity.ok(produitService.countProduits());
    }

    @PostMapping("/{id}/decrease-stock")
    public ResponseEntity<Boolean> decreaseStock(@PathVariable Long id, @RequestParam Integer quantite) {
        return ResponseEntity.ok(produitService.decreaseStock(id, quantite));
    }
}
