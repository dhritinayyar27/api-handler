package com.epam.edp.demo.dto.moderation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for feedback moderation.
 * Contains the feedback text to be moderated by AI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackModerationRequest {

    /**
     * The feedback text to be moderated
     */
    private String feedbackText;

    /**
     * Optional: The tour ID for context
     */
    private String tourId;

    /**
     * Optional: The user ID who submitted the feedback
     */
    private String userId;
}
