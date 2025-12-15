package com.example.chatBot.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.base.url}")
    private String apiBaseUrl;

    private final WebClient webClient;
    private final Gson gson;

    public GeminiService() {
        this.webClient = WebClient.builder()
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.gson = new Gson();
    }

    public String getChatResponse(String userMessage) {
        try {
            logger.info("Sending message to Gemini API: {}", userMessage);

            // Request body banao
            String requestBody = buildRequestBody(userMessage);
            logger.debug("Request body: {}", requestBody);

            // Complete URL with API key
            String fullUrl = apiBaseUrl + "?key=" + apiKey;
            logger.debug("API URL: {}", fullUrl.replace(apiKey, "***"));

            // API call
            String response = webClient.post()
                    .uri(fullUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            logger.debug("Gemini API Response: {}", response);

            // Parse response
            String parsedResponse = parseGeminiResponse(response);
            logger.info("Parsed response: {}", parsedResponse);

            return parsedResponse;

        } catch (WebClientResponseException e) {
            logger.error("WebClient error - Status: {}, Body: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return "Error: " + e.getMessage();

        } catch (Exception e) {
            logger.error("Unexpected error calling Gemini API", e);
            return "Sorry, I encountered an error: " + e.getMessage();
        }
    }


    private String buildRequestBody(String userMessage) {
        JsonObject requestBody = new JsonObject();

        // Contents array
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();

        // Parts array
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", userMessage);
        parts.add(part);

        // Assemble
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);

        return gson.toJson(requestBody);
    }


    private String parseGeminiResponse(String response) {
        try {
            JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

            // Check for error
            if (jsonResponse.has("error")) {
                JsonObject error = jsonResponse.getAsJsonObject("error");
                String errorMessage = error.get("message").getAsString();
                logger.error("Gemini API error: {}", errorMessage);
                return "API Error: " + errorMessage;
            }

            // Parse candidates
            JsonArray candidates = jsonResponse.getAsJsonArray("candidates");

            if (candidates != null && candidates.size() > 0) {
                JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                JsonObject content = firstCandidate.getAsJsonObject("content");
                JsonArray parts = content.getAsJsonArray("parts");

                if (parts != null && parts.size() > 0) {
                    String text = parts.get(0).getAsJsonObject().get("text").getAsString();
                    return text;
                }
            }

            return "No response generated from Gemini.";

        } catch (Exception e) {
            logger.error("Error parsing Gemini response", e);
            return "Error parsing response: " + e.getMessage();
        }
    }
}
