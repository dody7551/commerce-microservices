package com.commerce.analyse.controller;

import com.commerce.analyse.dto.DashboardDTO;
import com.commerce.analyse.dto.TopProduitDTO;
import com.commerce.analyse.service.AnalyseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/analyses")
@RequiredArgsConstructor
public class AnalyseController {
    private final AnalyseService analyseService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard() {
        return ResponseEntity.ok(analyseService.getDashboard());
    }

    @GetMapping("/top-produits")
    public ResponseEntity<List<TopProduitDTO>> getTopProduits(@RequestParam(defaultValue = "5") int limite) {
        return ResponseEntity.ok(analyseService.getTopProduits(limite));
    }
}
