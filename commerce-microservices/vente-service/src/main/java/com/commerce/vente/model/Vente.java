package com.commerce.vente.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ventes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Vente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "produit_id", nullable = false)
    private Long produitId;

    @Column(name = "produit_nom")
    private String produitNom;

    @Column(nullable = false)
    private Integer quantite;

    @Column(name = "prix_unitaire", nullable = false)
    private BigDecimal prixUnitaire;

    @Column(name = "prix_total", nullable = false)
    private BigDecimal prixTotal;

    @Column(name = "date_vente")
    private LocalDateTime dateVente;

    private String client;

    @PrePersist
    protected void onCreate() {
        dateVente = LocalDateTime.now();
        if (prixUnitaire != null && quantite != null) {
            prixTotal = prixUnitaire.multiply(BigDecimal.valueOf(quantite));
        }
    }
}
