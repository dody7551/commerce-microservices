package com.commerce.produit.repository;

import com.commerce.produit.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByCategorie(String categorie);

    List<Produit> findByStockGreaterThan(Integer stock);

    List<Produit> findByStockLessThan(Integer seuil);

    List<Produit> findByNomContainingIgnoreCase(String nom);

    @Query("SELECT COUNT(p) FROM Produit p")
    Long countProduits();
}
