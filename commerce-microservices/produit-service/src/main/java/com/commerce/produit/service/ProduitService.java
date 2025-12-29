package com.commerce.produit.service;

import com.commerce.common.dto.ProduitDTO;
import com.commerce.produit.model.Produit;
import com.commerce.produit.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitService {
    private final ProduitRepository produitRepository;

    private ProduitDTO toDTO(Produit produit) {
        return new ProduitDTO(
                produit.getId(),
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getStock(),
                produit.getCategorie(),
                produit.getDateCreation()
        );
    }

    private Produit toEntity(ProduitDTO dto) {
        Produit produit = new Produit();
        produit.setId(dto.getId());
        produit.setNom(dto.getNom());
        produit.setDescription(dto.getDescription());
        produit.setPrix(dto.getPrix());
        produit.setStock(dto.getStock());
        produit.setCategorie(dto.getCategorie());
        return produit;
    }

    public List<ProduitDTO> getAllProduits() {
        return produitRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<ProduitDTO> getProduitById(Long id) {
        return produitRepository.findById(id).map(this::toDTO);
    }

    public ProduitDTO saveProduit(ProduitDTO produitDTO) {
        Produit produit = toEntity(produitDTO);
        return toDTO(produitRepository.save(produit));
    }

    public void deleteProduit(Long id) {
        produitRepository.deleteById(id);
    }

    public List<ProduitDTO> getProduitsEnStock() {
        return produitRepository.findByStockGreaterThan(0).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ProduitDTO> getProduitsStockFaible(int seuil) {
        return produitRepository.findByStockLessThan(seuil).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Long countProduits() {
        return produitRepository.countProduits();
    }

    public boolean decreaseStock(Long produitId, Integer quantite) {
        Optional<Produit> optProduit = produitRepository.findById(produitId);
        if (optProduit.isPresent()) {
            Produit produit = optProduit.get();
            if (produit.getStock() >= quantite) {
                produit.setStock(produit.getStock() - quantite);
                produitRepository.save(produit);
                return true;
            }
        }
        return false;
    }
}
