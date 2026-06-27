package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.moderation.FeedbackModerationRequest;
import com.epam.edp.demo.dto.moderation.FeedbackModerationResponse;
import com.epam.edp.demo.service.FeedbackModerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for feedback moderation endpoints.
 * Handles AI-based content moderation requests.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/moderation")
@RequiredArgsConstructor
@Tag(name = "Moderation", description = "AI-powered content moderation")
public class ModerationController {

    private final FeedbackModerationService feedbackModerationService;

    @Operation(summary = "Moderate feedback content using AI")
    @PostMapping("/moderate-feedback")
    public ResponseEntity<FeedbackModerationResponse> moderateFeedback(
            @Valid @RequestBody FeedbackModerationRequest request) {
        log.debug("Received moderation request for feedback: {} chars", request.getFeedbackText().length());
        FeedbackModerationResponse response = feedbackModerationService.moderate(request);
        return ResponseEntity.ok(response);
    }
}
