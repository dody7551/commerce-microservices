package com.commerce.chatbot.controller;

import com.commerce.chatbot.dto.ChatMessage;
import com.commerce.chatbot.dto.ChatResponse;
import com.commerce.chatbot.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatbotController {
    private final ChatbotService chatbotService;

    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatMessage message) {
        ChatResponse response = chatbotService.processMessage(message.getMessage());
        return ResponseEntity.ok(response);
    }
}
