package com.commerce.chatbot.service;

import com.commerce.chatbot.client.ProduitClient;
import com.commerce.chatbot.client.VenteClient;
import com.commerce.chatbot.dto.ChatResponse;
import com.commerce.chatbot.dto.ProduitDTO;
import com.commerce.chatbot.dto.VenteDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatbotService {

    private final VenteClient venteClient;
    private final ProduitClient produitClient;

    public ChatResponse processMessage(String message) {
        String response = generateResponse(message.toLowerCase().trim());
        return new ChatResponse(response);
    }

    private String generateResponse(String message) {
        try {
            // Greetings - exact matches or start of sentence
            if (message.equals("bonjour") || message.equals("salut") || message.equals("hello") ||
                    message.startsWith("bonjour ") || message.startsWith("salut ") || message.startsWith("hello ")) {
                return "Bonjour ! 👋 Je suis là pour vous aider à analyser votre commerce. Vous pouvez me demander : " +
                        "💰 Mon chiffre d'affaires 🏆 Les produits les plus vendus 📦 L'état de mon stock 📊 Un résumé de mon activité. "
                        +
                        "Que souhaitez-vous savoir ?";
            }

            // Chiffre d'affaires - more specific matching
            if (message.contains("chiffre d'affaires") || message.contains("chiffre affaires") ||
                    message.contains("revenus") || message.contains("recettes") ||
                    (message.contains("chiffre") && message.contains("affaire"))) {
                ResponseEntity<BigDecimal> caResponse = venteClient.getChiffreAffairesTotal();
                ResponseEntity<Long> ventesResponse = venteClient.countVentes();
                BigDecimal ca = caResponse.getBody() != null ? caResponse.getBody() : BigDecimal.ZERO;
                Long ventes = ventesResponse.getBody() != null ? ventesResponse.getBody() : 0L;
                String caFormatted = formatMoney(ca);
                return "💰 **Chiffre d'affaires total** : **" + caFormatted + " DH**\n" +
                        "Nombre de ventes : " + ventes + "\n📈 Continuez ainsi !";
            }

            // Top produits / produits les plus vendus
            if (message.contains("plus vendu") || message.contains("top produit") ||
                    message.contains("meilleur produit") || message.contains("produits les plus") ||
                    (message.contains("produit") && message.contains("vendu"))) {

                ResponseEntity<List<VenteDTO>> ventesResponse = venteClient.getAllVentes();
                List<VenteDTO> ventes = ventesResponse.getBody();

                if (ventes == null || ventes.isEmpty()) {
                    return "📦 Aucune vente enregistrée pour le moment. Les produits les plus vendus apparaîtront ici après vos premières ventes.";
                }

                // Grouper par produitId et compter les quantités
                Map<Long, Long> ventesProduit = ventes.stream()
                        .collect(Collectors.groupingBy(VenteDTO::getProduitId,
                                Collectors.summingLong(VenteDTO::getQuantite)));

                Map<Long, BigDecimal> revenuProduit = ventes.stream()
                        .collect(Collectors.groupingBy(VenteDTO::getProduitId,
                                Collectors.reducing(BigDecimal.ZERO,
                                        v -> v.getPrixTotal() != null ? v.getPrixTotal() : BigDecimal.ZERO,
                                        BigDecimal::add)));

                // Trier par quantité vendue
                List<Map.Entry<Long, Long>> sortedVentes = ventesProduit.entrySet().stream()
                        .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                        .limit(5)
                        .toList();

                StringBuilder sb = new StringBuilder("🏆 **Top produits les plus vendus** :\n");
                int rank = 1;
                for (Map.Entry<Long, Long> entry : sortedVentes) {
                    try {
                        ResponseEntity<ProduitDTO> produitResponse = produitClient.getProduitById(entry.getKey());
                        ProduitDTO produit = produitResponse.getBody();
                        String nomProduit = produit != null ? produit.getNom() : "Produit #" + entry.getKey();
                        BigDecimal ca = revenuProduit.getOrDefault(entry.getKey(), BigDecimal.ZERO);
                        sb.append(rank++).append(". **").append(nomProduit).append("** - ")
                                .append(entry.getValue()).append(" unités vendues (")
                                .append(formatMoney(ca)).append(" DH)\n");
                    } catch (Exception ex) {
                        log.warn("Could not fetch product with id {}", entry.getKey());
                    }
                }
                return sb.toString();
            }

            // Stock
            if (message.contains("stock") || message.contains("inventaire")) {
                ResponseEntity<Long> produitsResponse = produitClient.countProduits();
                Long produits = produitsResponse.getBody() != null ? produitsResponse.getBody() : 0L;
                return "📦 **État du stock** : " + produits + " produits en catalogue.\n" +
                        "✅ Consultez la section Produits pour voir les détails de stock.";
            }

            // Résumé / analyse
            if (message.contains("résumé") || message.contains("resume") ||
                    message.contains("activité") || message.contains("bilan")) {
                ResponseEntity<BigDecimal> caResponse = venteClient.getChiffreAffairesTotal();
                ResponseEntity<Long> ventesResponse = venteClient.countVentes();
                ResponseEntity<Long> produitsResponse = produitClient.countProduits();

                BigDecimal ca = caResponse.getBody() != null ? caResponse.getBody() : BigDecimal.ZERO;
                Long ventes = ventesResponse.getBody() != null ? ventesResponse.getBody() : 0L;
                Long produits = produitsResponse.getBody() != null ? produitsResponse.getBody() : 0L;

                return "📊 **Résumé de votre activité** :\n" +
                        "💰 Chiffre d'affaires : " + formatMoney(ca) + " DH\n" +
                        "🛒 Ventes totales : " + ventes + "\n" +
                        "📦 Produits : " + produits + "\n" +
                        "✅ Votre commerce se porte bien !";
            }

            // Ventes (info générale)
            if (message.contains("combien de vente") || message.contains("nombre de vente") ||
                    message.contains("mes ventes")) {
                ResponseEntity<Long> ventesResponse = venteClient.countVentes();
                ResponseEntity<BigDecimal> caResponse = venteClient.getChiffreAffairesTotal();
                Long ventes = ventesResponse.getBody() != null ? ventesResponse.getBody() : 0L;
                BigDecimal ca = caResponse.getBody() != null ? caResponse.getBody() : BigDecimal.ZERO;
                return "💰 Vous avez réalisé **" + ventes + " ventes** pour un total de **" +
                        formatMoney(ca) + " DH**.\n" +
                        "Pour enregistrer une nouvelle vente, allez dans la section Ventes.";
            }

            // Merci
            if (message.equals("merci") || message.startsWith("merci ") || message.endsWith(" merci")) {
                return "Je vous en prie ! 😊 N'hésitez pas si vous avez d'autres questions sur votre activité.";
            }

            // Aide
            if (message.contains("aide") || message.contains("help") || message.equals("?")) {
                return "🤖 Je peux vous aider avec :\n" +
                        "💰 \"chiffre d'affaires\" - Voir votre CA total\n" +
                        "🏆 \"produit le plus vendu\" - Top des ventes\n" +
                        "📦 \"état du stock\" - Nombre de produits\n" +
                        "📊 \"résumé\" - Bilan de votre activité";
            }

            // Default - unknown question
            return "Je n'ai pas compris votre question. 🤔\n" +
                    "Essayez de me demander :\n" +
                    "• Mon chiffre d'affaires\n" +
                    "• Le produit le plus vendu\n" +
                    "• L'état du stock\n" +
                    "• Un résumé de mon activité";

        } catch (Exception e) {
            log.error("Error processing chatbot message: {}", e.getMessage(), e);
            return "Désolé, je n'ai pas pu récupérer les informations pour le moment. Veuillez réessayer.";
        }
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null)
            return "0,00";
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
}
