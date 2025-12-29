package com.commerce.analyse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    private BigDecimal chiffreAffairesTotal;
    private BigDecimal chiffreAffairesMoisActuel;
    private Long nombreVentes;
    private Long nombreVentesMoisActuel;
    private Long nombreProduits;
    private Long nombreProduitsEnStock;
    private Integer produitsStockFaible;
    private List<TopProduitDTO> topProduits;
}
