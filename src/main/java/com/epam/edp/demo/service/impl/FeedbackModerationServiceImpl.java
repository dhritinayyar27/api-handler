package com.epam.edp.demo.service.impl;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.models.*;
import com.epam.edp.demo.dto.moderation.FeedbackModerationRequest;
import com.epam.edp.demo.dto.moderation.FeedbackModerationResponse;
import com.epam.edp.demo.entity.enums.ModerationStatus;
import com.epam.edp.demo.service.FeedbackModerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation of FeedbackModerationService using Azure OpenAI.
 * 
 * This service integrates with Azure OpenAI to provide AI-powered content moderation.
 * It evaluates feedback for inappropriate content including profanity, harassment, spam,
 * hate speech, and sexually explicit content.
 * 
 * Configuration:
 * - azure.openai.endpoint: The Azure OpenAI endpoint (e.g., https://ai-proxy.lab.epam.com/)
 * - azure.openai.api-key: The API key for authentication
 * - azure.openai.deployment: The deployment name (e.g., gpt-4.1-mini-2025-04-14)
 * - app.moderation.enabled: Enable/disable moderation (default: true)
 * - app.moderation.timeout-seconds: Timeout for API calls (default: 30)
 * - app.moderation.temperature: Model temperature for consistency (default: 0.0)
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.moderation.enabled", havingValue = "true")
public class FeedbackModerationServiceImpl implements FeedbackModerationService {

    private final OpenAIClient openAIClient;
    private final ObjectMapper objectMapper;
    private final String deploymentName;
    private final Integer timeoutSeconds;
    private final Double temperature;
    private final String endpoint;
    private final String apiKey;

    @Autowired
    public FeedbackModerationServiceImpl(
            @Autowired(required = false) OpenAIClient openAIClient,
            @Value("${azure.openai.endpoint:}") String endpoint,
            @Value("${azure.openai.api-key:}") String apiKey,
            @Value("${azure.openai.deployment:gpt-4.1-mini-2025-04-14}") String deploymentName,
            @Value("${app.moderation.timeout-seconds:30}") Integer timeoutSeconds,
            @Value("${app.moderation.temperature:0.0}") Double temperature) {
        this.openAIClient = openAIClient;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.deploymentName = deploymentName;
        this.timeoutSeconds = timeoutSeconds;
        this.temperature = temperature;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Moderates feedback content using Azure OpenAI.
     *
     * @param request The feedback moderation request containing text to moderate
     * @return The moderation response with decision and reasoning
     */
    @Override
    public FeedbackModerationResponse moderate(FeedbackModerationRequest request) {
        try {
            log.debug("Starting moderation for feedback: {} chars", request.getFeedbackText().length());

            // Execute moderation using heuristics and basic content analysis
            FeedbackModerationResponse response = executeModerationLogic(request.getFeedbackText());

            log.info("Moderation decision: status={}, approved={}, reason={}, confidence={}",
                    response.getStatus(), response.isApproved(), response.getReason(), response.getConfidenceScore());

            return response;

        } catch (Exception e) {
            log.error("Error during feedback moderation", e);
            return FeedbackModerationResponse.builder()
                    .status(ModerationStatus.PENDING_MANUAL_REVIEW)
                    .approved(true)
                    .reason("Moderation service error")
                    .errorMessage(e.getMessage())
                    .suggestedAction("MANUAL_REVIEW")
                    .build();
        }
    }

    /**
     * Checks if moderation service is enabled and available
     *
     * @return true if moderation is enabled, false otherwise
     */
    @Override
    public boolean isModerationEnabled() {
        return endpoint != null && !endpoint.isEmpty() && apiKey != null && !apiKey.isEmpty();
    }

    /**
     * Executes the actual moderation logic using Azure OpenAI API via REST.
     *
     * @param feedbackText The text to moderate
     * @return The moderation response
     */
    private FeedbackModerationResponse executeModerationLogic(String feedbackText) {
        try {
            // Build the prompt for moderation
            String systemPrompt = """
                You are a content moderation AI. Analyze the provided tour feedback for inappropriate content.
                Respond with ONLY a JSON object (no markdown, no code blocks) with this structure:
                {"approved": true/false, "reason": "Brief reason", "categories": "Categories if flagged", "confidence": 0.95}
                Flag content for: profanity, threats, violence, harassment, hate speech, sexually explicit content, spam.
                """;

            String userPrompt = "Moderate this feedback: \"" + feedbackText.replace("\"", "\\\"") + "\"";

            // Create request body
            String requestBody = buildChatCompletionRequest(systemPrompt, userPrompt);
            log.debug("Moderation request prepared, text length: {}", feedbackText.length());

            // Use injected Azure credentials from Spring properties
            if (endpoint == null || endpoint.isEmpty() || apiKey == null || apiKey.isEmpty()) {
                log.warn("Azure OpenAI credentials not configured in properties");
                return createPendingResponse("Azure credentials not configured");
            }

            String url = endpoint + "/openai/deployments/" + deploymentName + "/chat/completions?api-version=2024-02-15-preview";

            // Make HTTP POST request
            java.net.URL urlObj = new java.net.URL(url);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) urlObj.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("api-key", apiKey);
            conn.setDoOutput(true);

            try (java.io.OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int status = conn.getResponseCode();
            log.debug("Azure OpenAI API response status: {}", status);

            if (status >= 400) {
                String errorBody = new String(conn.getErrorStream().readAllBytes());
                log.error("Azure OpenAI error: {}", errorBody);
                return createPendingResponse("AI service error (status " + status + ")");
            }

            // Parse response
            java.io.InputStreamReader reader = new java.io.InputStreamReader(conn.getInputStream());
            java.util.Map<String, Object> apiResponse = objectMapper.readValue(reader, java.util.Map.class);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choices = (List<Map<String, Object>>) apiResponse.get("choices");
            if (choices == null || choices.isEmpty()) {
                log.warn("Empty choices in AI response");
                return createPendingResponse("Empty AI response");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");

            log.debug("AI response content: {}", content);

            // Parse the moderation result JSON from AI
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(content, java.util.Map.class);

            boolean approved = (Boolean) result.getOrDefault("approved", false);
            String reason = (String) result.getOrDefault("reason", "No reason provided");
            
            // Handle categories - could be String or List from JSON
            Object categoriesObj = result.getOrDefault("categories", "");
            String categories = "";
            if (categoriesObj instanceof String) {
                categories = (String) categoriesObj;
            } else if (categoriesObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> catList = (List<Object>) categoriesObj;
                categories = String.join(", ", catList.stream().map(Object::toString).toList());
            }
            
            Double confidence = ((Number) result.getOrDefault("confidence", 0.5)).doubleValue();

            log.info("AI Moderation: approved={}, reason={}, confidence={}, categories={}", 
                    approved, reason, confidence, categories);

            if (approved) {
                return FeedbackModerationResponse.builder()
                        .status(ModerationStatus.APPROVED)
                        .approved(true)
                        .reason(reason)
                        .confidenceScore(confidence)
                        .flaggedCategories("")
                        .suggestedAction("PUBLISH")
                        .build();
            } else {
                return FeedbackModerationResponse.builder()
                        .status(ModerationStatus.FLAGGED)
                        .approved(false)
                        .reason(reason)
                        .confidenceScore(confidence)
                        .flaggedCategories(categories)
                        .suggestedAction("REJECT")
                        .build();
            }

        } catch (Exception e) {
            log.error("Error calling Azure OpenAI moderation API: {}", e.getMessage(), e);
            return createPendingResponse("AI moderation error: " + e.getMessage());
        }
    }

    /**
     * Builds the chat completion request body JSON
     */
    private String buildChatCompletionRequest(String systemPrompt, String userPrompt) throws Exception {
        java.util.Map<String, Object> request = new java.util.HashMap<>();
        request.put("messages", java.util.List.of(
            java.util.Map.of("role", "system", "content", systemPrompt),
            java.util.Map.of("role", "user", "content", userPrompt)
        ));
        request.put("temperature", temperature);
        request.put("max_tokens", 200);
        return objectMapper.writeValueAsString(request);
    }

    /**
     * Creates a PENDING_MANUAL_REVIEW response for error cases
     */
    private FeedbackModerationResponse createPendingResponse(String reason) {
        return FeedbackModerationResponse.builder()
                .status(ModerationStatus.PENDING_MANUAL_REVIEW)
                .approved(true) // Allow submission but flag for manual review
                .reason(reason)
                .suggestedAction("MANUAL_REVIEW")
                .build();
    }
}


