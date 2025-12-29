package com.commerce.analyse.client;

import com.commerce.common.dto.ProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@FeignClient(name = "PRODUIT-SERVICE")
public interface ProduitClient {
    @GetMapping("/api/produits/{id}")
    ResponseEntity<ProduitDTO> getProduitById(@PathVariable("id") Long id);

    @GetMapping("/api/produits")
    ResponseEntity<List<ProduitDTO>> getAllProduits();

    @GetMapping("/api/produits/count")
    ResponseEntity<Long> countProduits();

    @GetMapping("/api/produits/en-stock")
    ResponseEntity<List<ProduitDTO>> getProduitsEnStock();

    @GetMapping("/api/produits/stock-faible")
    ResponseEntity<List<ProduitDTO>> getProduitsStockFaible(@RequestParam("seuil") int seuil);
}
