package com.commerce.vente.repository;

import com.commerce.vente.model.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VenteRepository extends JpaRepository<Vente, Long> {
    List<Vente> findByProduitId(Long produitId);

    List<Vente> findByClient(String client);

    List<Vente> findByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);

    @Query("SELECT SUM(v.prixTotal) FROM Vente v")
    BigDecimal getChiffreAffairesTotal();

    @Query("SELECT SUM(v.prixTotal) FROM Vente v WHERE v.dateVente BETWEEN :debut AND :fin")
    BigDecimal getChiffreAffairesEntreDates(LocalDateTime debut, LocalDateTime fin);

    @Query("SELECT v.produitId, SUM(v.quantite) as totalQte FROM Vente v GROUP BY v.produitId ORDER BY totalQte DESC")
    List<Object[]> getProduitsLesPlusVendus();
}
