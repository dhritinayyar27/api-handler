package com.epam.edp.demo.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponseDTO {
    private String message;
    private String moderationStatus;  // e.g., "APPROVED", "PENDING_MANUAL_REVIEW", "FLAGGED"
    private Boolean isExplicit;       // true if content is explicit/flagged

    // Backward compatibility constructor for single message parameter
    public MessageResponseDTO(String message) {
        this.message = message;
        this.moderationStatus = null;
        this.isExplicit = null;
    }
}
