package com.codeassist.ai_code_assistant.client;

import com.codeassist.ai_code_assistant.exception.AiServiceException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${gemini.api.key}") String apiKey,
                        @Value("${gemini.model}") String model,
                        @Value("${gemini.base-url}") String baseUrl,
                        @Value("${gemini.timeout-seconds:60}") int timeoutSeconds) {
        this.apiKey = apiKey;
        this.model = model;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public String generateText(String systemPrompt, String userMessage) {
        return generate(systemPrompt, userMessage, false);
    }

    public String generateJson(String systemPrompt, String userMessage) {
        return generate(systemPrompt, userMessage, true);
    }

    private String generate(String systemPrompt, String userMessage, boolean jsonMode) {
        if (apiKey == null || apiKey.isBlank()) {
            log.error("GEMINI_API_KEY is not set");
            throw new AiServiceException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The AI service is not configured on the server.");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("system_instruction", Map.of(
                "parts", List.of(Map.of("text", systemPrompt))));
        requestBody.put("contents", List.of(Map.of(
                "parts", List.of(Map.of("text", userMessage)))));
        if (jsonMode) {
            requestBody.put("generationConfig", Map.of("responseMimeType", "application/json"));
        }

        long start = System.nanoTime();
        try {
            GeminiResponse response = restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .body(requestBody)
                    .retrieve()
                    .body(GeminiResponse.class);

            log.info("Gemini call succeeded in {} ms", (System.nanoTime() - start) / 1_000_000);
            return extractText(response);

        } catch (RestClientResponseException ex) {
            log.warn("Gemini call returned an error after {} ms", (System.nanoTime() - start) / 1_000_000);
            throw mapHttpError(ex);
        } catch (ResourceAccessException ex) {
            log.warn("Gemini call failed after {} ms: {} | cause: {}",
                    (System.nanoTime() - start) / 1_000_000, ex.getMessage(), String.valueOf(ex.getCause()));
            throw new AiServiceException(HttpStatus.GATEWAY_TIMEOUT,
                    "The AI service did not respond in time. Please try again.", ex);
        }
    }
    private AiServiceException mapHttpError(RestClientResponseException ex) {
        int code = ex.getStatusCode().value();
        log.warn("Gemini returned HTTP {}: {}", code, ex.getResponseBodyAsString());

        if (code == 429) {
            return new AiServiceException(HttpStatus.TOO_MANY_REQUESTS,
                    "AI usage limit reached. Please wait a minute and try again.", ex);
        }
        if (code == 400 || code == 401 || code == 403) {
            return new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI service rejected the request. Check the server's API key and settings.", ex);
        }
        return new AiServiceException(HttpStatus.BAD_GATEWAY,
                "The AI service is temporarily unavailable. Please try again later.", ex);
    }

    private String extractText(GeminiResponse response) {
        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI service returned no answer.");
        }
        Content content = response.candidates().get(0).content();
        if (content == null || content.parts() == null || content.parts().isEmpty()
                || content.parts().get(0).text() == null) {
            throw new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI service returned an empty answer.");
        }
        return content.parts().get(0).text();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiResponse(List<Candidate> candidates) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidate(Content content) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(List<Part> parts) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Part(String text) { }
}