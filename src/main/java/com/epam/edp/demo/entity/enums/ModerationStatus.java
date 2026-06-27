package com.epam.edp.demo.entity.enums;

/**
 * Enum representing the moderation status of feedback content.
 * Used for AI-based feedback moderation.
 */
public enum ModerationStatus {
    /**
     * Content has been approved and can be published
     */
    APPROVED,

    /**
     * Content has been flagged as inappropriate
     * User must be notified and prevented from publishing
     */
    FLAGGED,

    /**
     * Content requires manual review
     * User can retry or request admin review
     */
    NEEDS_REVIEW,

    /**
     * Moderation service is unavailable
     * Manual review required
     */
    PENDING_MANUAL_REVIEW
}
