package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.moderation.FeedbackModerationRequest;
import com.epam.edp.demo.dto.moderation.FeedbackModerationResponse;

/**
 * Service interface for AI-based feedback moderation.
 * Handles content moderation using Azure OpenAI.
 */
public interface FeedbackModerationService {

    /**
     * Moderates feedback content using Azure OpenAI.
     *
     * @param request The feedback moderation request containing text to moderate
     * @return The moderation response with decision and reasoning
     */
    FeedbackModerationResponse moderate(FeedbackModerationRequest request);

    /**
     * Checks if moderation service is enabled
     *
     * @return true if moderation is enabled, false otherwise
     */
    boolean isModerationEnabled();
}
