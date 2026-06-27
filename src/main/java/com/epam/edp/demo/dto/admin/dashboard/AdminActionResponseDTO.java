package com.epam.edp.demo.dto.admin.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic success response DTO for admin dashboard operations.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminActionResponseDTO {

    private boolean success;

    private String message;

    private String userId;

    private String email;

    public static AdminActionResponseDTO success(String message) {
        return AdminActionResponseDTO.builder()
                .success(true)
                .message(message)
                .build();
    }

    public static AdminActionResponseDTO success(String message, String userId, String email) {
        return AdminActionResponseDTO.builder()
                .success(true)
                .message(message)
                .userId(userId)
                .email(email)
                .build();
    }

    public static AdminActionResponseDTO failure(String message) {
        return AdminActionResponseDTO.builder()
                .success(false)
                .message(message)
                .build();
    }
}

