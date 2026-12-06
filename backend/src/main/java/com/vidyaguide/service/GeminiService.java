package com.vidyaguide.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidyaguide.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${app.gemini.api-key:}")
    private String apiKey;

    @Value("${app.gemini.model:gemini-3.5-flash-lite}")
    private String model;

    @Value("${app.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String baseUrl;

    public GeminiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String generateText(String systemInstruction, String prompt, boolean expectJson) {
        if (!isConfigured()) {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Google Gemini API key is not configured. Set the GEMINI_API_KEY environment variable on the backend server."
            );
        }

        try {
            Map<String, Object> generationConfig = expectJson
                    ? Map.of("temperature", 0.0, "topP", 0.1, "topK", 1, "responseMimeType", "application/json")
                    : Map.of("temperature", 0.5);

            Map<String, Object> bodyMap = Map.of(
                    "systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))),
                    "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", generationConfig
            );

            String requestBody = objectMapper.writeValueAsString(bodyMap);

            List<String> candidateModels = new java.util.ArrayList<>();
            candidateModels.add(model);
            for (String fallback : List.of("gemini-3.5-flash-lite", "gemini-flash-lite-latest", "gemini-3.5-flash", "gemini-3.6-flash")) {
                if (!candidateModels.contains(fallback)) {
                    candidateModels.add(fallback);
                }
            }

            HttpResponse<String> lastResponse = null;
            Exception lastException = null;
            for (String currentModel : candidateModels) {
                lastResponse = null;
                String endpoint = String.format("%s/%s:generateContent?key=%s", baseUrl, currentModel, apiKey.trim());
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(endpoint))
                        .timeout(Duration.ofSeconds(25))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build();

                try {
                    lastResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                    int code = lastResponse.statusCode();
                    if (code >= 200 && code < 300) {
                        lastException = null;
                        break;
                    }
                    if (code != 404 && code != 429 && code != 503) {
                        throw new ApiException(
                                HttpStatus.BAD_GATEWAY,
                                "Gemini API returned status " + code + ": " + extractErrorMessage(lastResponse.body())
                        );
                    }
                } catch (ApiException ex) {
                    throw ex;
                } catch (Exception ex) {
                    lastException = ex;
                }
            }

            if (lastResponse == null || lastResponse.statusCode() < 200 || lastResponse.statusCode() >= 300) {
                if (lastException != null && lastResponse == null) {
                    throw new ApiException(HttpStatus.BAD_GATEWAY, "Failed to communicate with Gemini AI: " + lastException.getMessage());
                }
                int code = lastResponse != null ? lastResponse.statusCode() : 502;
                String msg = lastResponse != null ? extractErrorMessage(lastResponse.body()) : "No response";
                throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini API returned status " + code + ": " + msg);
            }

            JsonNode root = objectMapper.readTree(lastResponse.body());
            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini API returned an empty response.");
            }
            String text = candidates.get(0).path("content").path("parts").get(0).path("text").asText();
            if (expectJson) {
                return stripMarkdownCodeFence(text);
            }
            return text;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Failed to communicate with Gemini AI: " + ex.getMessage());
        }
    }

    public JsonNode generateJson(String systemInstruction, String prompt) {
        String raw = generateText(systemInstruction, prompt, true);
        try {
            return objectMapper.readTree(raw);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "AI response could not be parsed as structured JSON.");
        }
    }

    private String stripMarkdownCodeFence(String text) {
        if (text == null) return "";
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private String extractErrorMessage(String body) {
        try {
            JsonNode node = objectMapper.readTree(body);
            String msg = node.path("error").path("message").asText();
            return msg.isBlank() ? body : msg;
        } catch (Exception e) {
            return body;
        }
    }
}
