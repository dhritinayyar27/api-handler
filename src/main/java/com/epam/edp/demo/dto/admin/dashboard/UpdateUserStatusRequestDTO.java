package com.epam.edp.demo.dto.admin.dashboard;

import com.epam.edp.demo.entity.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a user's status (Block, Activate, Archive).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserStatusRequestDTO {

    @NotNull(message = "Action is required")
    private UserAction action;

    /**
     * Available actions for updating user status.
     */
    public enum UserAction {
        BLOCK,
        ACTIVATE,
        ARCHIVE,
        UNARCHIVE
    }
}

