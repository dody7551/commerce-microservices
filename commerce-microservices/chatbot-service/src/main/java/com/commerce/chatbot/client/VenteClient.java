package com.commerce.chatbot.client;

import com.commerce.chatbot.dto.VenteDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "VENTE-SERVICE")
public interface VenteClient {
    @GetMapping("/api/ventes")
    ResponseEntity<List<VenteDTO>> getAllVentes();

    @GetMapping("/api/ventes/count")
    ResponseEntity<Long> countVentes();

    @GetMapping("/api/ventes/chiffre-affaires")
    ResponseEntity<BigDecimal> getChiffreAffairesTotal();
}
