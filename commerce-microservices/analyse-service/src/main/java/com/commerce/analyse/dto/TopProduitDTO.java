package com.commerce.analyse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopProduitDTO {
    private Long produitId;
    private String nom;
    private String categorie;
    private Long quantiteVendue;
    private BigDecimal chiffreAffaires;
    private Integer stockActuel;
}
