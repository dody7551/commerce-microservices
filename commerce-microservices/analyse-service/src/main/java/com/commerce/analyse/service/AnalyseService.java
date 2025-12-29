package com.commerce.analyse.service;

import com.commerce.analyse.client.ProduitClient;
import com.commerce.analyse.client.VenteClient;
import com.commerce.analyse.dto.*;
import com.commerce.common.dto.ProduitDTO;
import com.commerce.common.dto.VenteDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyseService {
    private final ProduitClient produitClient;
    private final VenteClient venteClient;

    public DashboardDTO getDashboard() {
        DashboardDTO dashboard = new DashboardDTO();
        try {
            ResponseEntity<BigDecimal> caResponse = venteClient.getChiffreAffairesTotal();
            dashboard.setChiffreAffairesTotal(caResponse.getBody() != null ? caResponse.getBody() : BigDecimal.ZERO);

            ResponseEntity<Long> ventesCountResponse = venteClient.countVentes();
            dashboard.setNombreVentes(ventesCountResponse.getBody() != null ? ventesCountResponse.getBody() : 0L);

            ResponseEntity<Long> produitsCountResponse = produitClient.countProduits();
            dashboard.setNombreProduits(produitsCountResponse.getBody() != null ? produitsCountResponse.getBody() : 0L);

            ResponseEntity<List<ProduitDTO>> enStockResponse = produitClient.getProduitsEnStock();
            dashboard.setNombreProduitsEnStock(enStockResponse.getBody() != null ? (long) enStockResponse.getBody().size() : 0L);

            ResponseEntity<List<ProduitDTO>> stockFaibleResponse = produitClient.getProduitsStockFaible(10);
            dashboard.setProduitsStockFaible(stockFaibleResponse.getBody() != null ? stockFaibleResponse.getBody().size() : 0);

            LocalDateTime debutMois = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime finMois = LocalDateTime.now();

            ResponseEntity<BigDecimal> caMoisResponse = venteClient.getChiffreAffairesEntreDates(debutMois, finMois);
            dashboard.setChiffreAffairesMoisActuel(caMoisResponse.getBody() != null ? caMoisResponse.getBody() : BigDecimal.ZERO);

            ResponseEntity<List<VenteDTO>> ventesMoisResponse = venteClient.getVentesEntreDates(debutMois, finMois);
            dashboard.setNombreVentesMoisActuel(ventesMoisResponse.getBody() != null ? (long) ventesMoisResponse.getBody().size() : 0L);

            dashboard.setTopProduits(getTopProduits(5));
        } catch (Exception e) {
            log.error("Error building dashboard", e);
        }
        return dashboard;
    }

    public List<TopProduitDTO> getTopProduits(int limit) {
        List<TopProduitDTO> topProduits = new ArrayList<>();
        try {
            ResponseEntity<List<VenteDTO>> ventesResponse = venteClient.getAllVentes();
            List<VenteDTO> ventes = ventesResponse.getBody();

            if (ventes == null || ventes.isEmpty()) {
                return topProduits;
            }

            Map<Long, Long> ventesProduit = ventes.stream()
                    .collect(Collectors.groupingBy(VenteDTO::getProduitId,
                            Collectors.summingLong(VenteDTO::getQuantite)));

            Map<Long, BigDecimal> revenuProduit = ventes.stream()
                    .collect(Collectors.groupingBy(VenteDTO::getProduitId,
                            Collectors.reducing(BigDecimal.ZERO,
                                    v -> v.getPrixTotal() != null ? v.getPrixTotal() : BigDecimal.ZERO,
                                    BigDecimal::add)));

            List<Map.Entry<Long, Long>> sortedVentes = ventesProduit.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(limit)
                    .toList();

            for (Map.Entry<Long, Long> entry : sortedVentes) {
                try {
                    ResponseEntity<ProduitDTO> produitResponse = produitClient.getProduitById(entry.getKey());
                    ProduitDTO produit = produitResponse.getBody();
                    if (produit != null) {
                        BigDecimal ca = revenuProduit.getOrDefault(entry.getKey(), BigDecimal.ZERO);
                        TopProduitDTO dto = new TopProduitDTO(
                                produit.getId(), produit.getNom(), produit.getCategorie(),
                                entry.getValue(), ca, produit.getStock());
                        topProduits.add(dto);
                    }
                } catch (Exception ex) {
                    log.warn("Could not fetch product with id {}: {}", entry.getKey(), ex.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error getting top products", e);
        }
        return topProduits;
    }
}
