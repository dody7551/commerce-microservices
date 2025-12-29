package com.commerce.analyse.client;

import com.commerce.common.dto.VenteDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@FeignClient(name = "VENTE-SERVICE")
public interface VenteClient {
    @GetMapping("/api/ventes")
    ResponseEntity<List<VenteDTO>> getAllVentes();

    @GetMapping("/api/ventes/count")
    ResponseEntity<Long> countVentes();

    @GetMapping("/api/ventes/chiffre-affaires")
    ResponseEntity<BigDecimal> getChiffreAffairesTotal();

    @GetMapping("/api/ventes/chiffre-affaires/periode")
    ResponseEntity<BigDecimal> getChiffreAffairesEntreDates(
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin);

    @GetMapping("/api/ventes/periode")
    ResponseEntity<List<VenteDTO>> getVentesEntreDates(
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin);
}
