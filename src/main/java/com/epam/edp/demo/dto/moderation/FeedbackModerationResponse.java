package com.epam.edp.demo.dto.moderation;

import com.epam.edp.demo.entity.enums.ModerationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for feedback moderation result.
 * Contains the AI moderation decision and reasoning.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackModerationResponse {

    /**
     * The moderation decision status
     */
    private ModerationStatus status;

    /**
     * Whether the content is approved (true) or flagged (false)
     */
    private boolean approved;

    /**
     * Reason for the moderation decision (e.g., "Contains explicit language", "Approved for publication")
     */
    private String reason;

    /**
     * Confidence score (0.0 to 1.0) of the moderation decision
     */
    private Double confidenceScore;

    /**
     * Flagged categories (e.g., "PROFANITY", "HARASSMENT", "SPAM")
     */
    private String flaggedCategories;

    /**
     * Suggested action for the user
     */
    private String suggestedAction;

    /**
     * Error message if moderation failed
     */
    private String errorMessage;
}
