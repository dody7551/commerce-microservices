package com.commerce.vente.controller;

import com.commerce.common.dto.VenteDTO;
import com.commerce.vente.service.VenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ventes")
@RequiredArgsConstructor
public class VenteController {
    private final VenteService venteService;

    @GetMapping
    public ResponseEntity<List<VenteDTO>> getAllVentes() {
        return ResponseEntity.ok(venteService.getAllVentes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VenteDTO> getVenteById(@PathVariable Long id) {
        Optional<VenteDTO> vente = venteService.getVenteById(id);
        return vente.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createVente(@RequestBody VenteDTO vente) {
        try {
            VenteDTO nouvelleVente = venteService.saveVente(vente);
            return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleVente);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/produit/{produitId}")
    public ResponseEntity<List<VenteDTO>> getVentesByProduit(@PathVariable Long produitId) {
        return ResponseEntity.ok(venteService.getVentesByProduit(produitId));
    }

    @GetMapping("/client/{client}")
    public ResponseEntity<List<VenteDTO>> getVentesByClient(@PathVariable String client) {
        return ResponseEntity.ok(venteService.getVentesByClient(client));
    }

    @GetMapping("/periode")
    public ResponseEntity<List<VenteDTO>> getVentesEntreDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(venteService.getVentesEntreDates(debut, fin));
    }

    @GetMapping("/chiffre-affaires")
    public ResponseEntity<BigDecimal> getChiffreAffairesTotal() {
        return ResponseEntity.ok(venteService.getChiffreAffairesTotal());
    }

    @GetMapping("/chiffre-affaires/periode")
    public ResponseEntity<BigDecimal> getChiffreAffairesEntreDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(venteService.getChiffreAffairesEntreDates(debut, fin));
    }

    @GetMapping("/top-produits")
    public ResponseEntity<List<Object[]>> getProduitsLesPlusVendus() {
        return ResponseEntity.ok(venteService.getProduitsLesPlusVendus());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countVentes() {
        return ResponseEntity.ok(venteService.countVentes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVente(@PathVariable Long id) {
        venteService.deleteVente(id);
        return ResponseEntity.noContent().build();
    }
}
