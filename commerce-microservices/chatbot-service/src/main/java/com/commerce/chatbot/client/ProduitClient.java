package com.commerce.chatbot.client;

import com.commerce.chatbot.dto.ProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "PRODUIT-SERVICE")
public interface ProduitClient {
    @GetMapping("/api/produits")
    ResponseEntity<List<ProduitDTO>> getAllProduits();

    @GetMapping("/api/produits/{id}")
    ResponseEntity<ProduitDTO> getProduitById(@PathVariable("id") Long id);

    @GetMapping("/api/produits/count")
    ResponseEntity<Long> countProduits();
}
