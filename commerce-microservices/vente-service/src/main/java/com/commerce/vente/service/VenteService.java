package com.commerce.vente.service;

import com.commerce.common.dto.ProduitDTO;
import com.commerce.common.dto.VenteDTO;
import com.commerce.vente.client.ProduitClient;
import com.commerce.vente.model.Vente;
import com.commerce.vente.repository.VenteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class VenteService {
    private final VenteRepository venteRepository;
    private final ProduitClient produitClient;

    private VenteDTO toDTO(Vente vente) {
        VenteDTO dto = new VenteDTO();
        dto.setId(vente.getId());
        dto.setProduitId(vente.getProduitId());
        dto.setQuantite(vente.getQuantite());
        dto.setPrixUnitaire(vente.getPrixUnitaire());
        dto.setPrixTotal(vente.getPrixTotal());
        dto.setDateVente(vente.getDateVente());
        dto.setClient(vente.getClient());

        // Use stored produitNom first, then try to fetch from product service
        if (vente.getProduitNom() != null) {
            dto.setProduitNom(vente.getProduitNom());
        } else {
            try {
                ResponseEntity<ProduitDTO> response = produitClient.getProduitById(vente.getProduitId());
                if (response.getBody() != null) {
                    dto.setProduitNom(response.getBody().getNom());
                }
            } catch (Exception e) {
                log.warn("Could not fetch product name for produitId: {}", vente.getProduitId());
            }
        }
        return dto;
    }

    private Vente toEntity(VenteDTO dto) {
        Vente vente = new Vente();
        vente.setId(dto.getId());
        vente.setProduitId(dto.getProduitId());
        vente.setProduitNom(dto.getProduitNom());
        vente.setQuantite(dto.getQuantite());
        vente.setPrixUnitaire(dto.getPrixUnitaire());
        vente.setPrixTotal(dto.getPrixTotal());
        vente.setDateVente(dto.getDateVente());
        vente.setClient(dto.getClient());
        return vente;
    }

    public VenteDTO saveVente(VenteDTO venteDTO) {
        ResponseEntity<ProduitDTO> response = produitClient.getProduitById(venteDTO.getProduitId());
        if (response.getBody() == null) {
            throw new RuntimeException("Produit non trouvé: " + venteDTO.getProduitId());
        }
        ProduitDTO produit = response.getBody();

        if (produit.getStock() < venteDTO.getQuantite()) {
            throw new RuntimeException("Stock insuffisant. Stock disponible: " + produit.getStock());
        }

        if (venteDTO.getPrixUnitaire() == null) {
            venteDTO.setPrixUnitaire(produit.getPrix());
        }
        venteDTO.setPrixTotal(venteDTO.getPrixUnitaire().multiply(BigDecimal.valueOf(venteDTO.getQuantite())));

        // Store product name at sale time
        venteDTO.setProduitNom(produit.getNom());

        ResponseEntity<Boolean> stockResponse = produitClient.decreaseStock(venteDTO.getProduitId(),
                venteDTO.getQuantite());
        if (stockResponse.getBody() == null || !stockResponse.getBody()) {
            throw new RuntimeException("Impossible de mettre à jour le stock");
        }

        Vente vente = toEntity(venteDTO);
        Vente saved = venteRepository.save(vente);
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<VenteDTO> getAllVentes() {
        return venteRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<VenteDTO> getVenteById(Long id) {
        return venteRepository.findById(id).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public List<VenteDTO> getVentesByProduit(Long produitId) {
        return venteRepository.findByProduitId(produitId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VenteDTO> getVentesByClient(String client) {
        return venteRepository.findByClient(client).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VenteDTO> getVentesEntreDates(LocalDateTime debut, LocalDateTime fin) {
        return venteRepository.findByDateVenteBetween(debut, fin).stream().map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal getChiffreAffairesTotal() {
        BigDecimal ca = venteRepository.getChiffreAffairesTotal();
        return ca != null ? ca : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getChiffreAffairesEntreDates(LocalDateTime debut, LocalDateTime fin) {
        BigDecimal ca = venteRepository.getChiffreAffairesEntreDates(debut, fin);
        return ca != null ? ca : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Object[]> getProduitsLesPlusVendus() {
        return venteRepository.getProduitsLesPlusVendus();
    }

    public void deleteVente(Long id) {
        venteRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countVentes() {
        return venteRepository.count();
    }
}
