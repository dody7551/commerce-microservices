package com.commerce.vente.client;

import com.commerce.common.dto.ProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "PRODUIT-SERVICE")
public interface ProduitClient {
    @GetMapping("/api/produits/{id}")
    ResponseEntity<ProduitDTO> getProduitById(@PathVariable("id") Long id);

    @PostMapping("/api/produits/{id}/decrease-stock")
    ResponseEntity<Boolean> decreaseStock(@PathVariable("id") Long id, @RequestParam("quantite") Integer quantite);
}
