package com.example.chatBot.controller;

import com.example.chatBot.dto.ChatRequest;
import com.example.chatBot.dto.ChatResponse;
import com.example.chatBot.service.GeminiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*") // All origins ke liye allow (development)
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatRequest request) {
        try {
            logger.info("Received chat request: {}", request.getMessage());

            String userMessage = request.getMessage();

            if (userMessage == null || userMessage.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ChatResponse("Message cannot be empty", getCurrentTimestamp()));
            }

            // Gemini se response
            String aiResponse = geminiService.getChatResponse(userMessage);

            ChatResponse response = new ChatResponse(aiResponse, getCurrentTimestamp());
            logger.info("Sending response: {}", response.getResponse());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error in sendMessage", e);
            return ResponseEntity.internalServerError()
                    .body(new ChatResponse("Internal server error: " + e.getMessage(),
                            getCurrentTimestamp()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Chatbot API is running! ✅");
    }

    @GetMapping("/test-gemini")
    public ResponseEntity<ChatResponse> testGemini() {
        String testResponse = geminiService.getChatResponse("Say hello in one word");
        return ResponseEntity.ok(new ChatResponse(testResponse, getCurrentTimestamp()));
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}