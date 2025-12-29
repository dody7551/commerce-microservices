package com.commerce.chatbot.client;

import com.commerce.chatbot.dto.DashboardDTO;
import com.commerce.chatbot.dto.TopProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@FeignClient(name = "ANALYSE-SERVICE")
public interface AnalyseClient {
    
    @GetMapping("/api/analyses/dashboard")
    DashboardDTO getDashboard();
    
    @GetMapping("/api/analyses/top-produits")
    List<TopProduitDTO> getTopProduits(@RequestParam(defaultValue = "5") int limite);
}
