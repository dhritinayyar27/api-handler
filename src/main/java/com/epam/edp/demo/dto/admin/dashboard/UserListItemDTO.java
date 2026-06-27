package com.epam.edp.demo.dto.admin.dashboard;

import com.epam.edp.demo.entity.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO representing a user item in the admin dashboard list.
 * Used for both Travel Agents and Admins lists.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserListItemDTO {

    private String id;

    private String name;

    private String email;

    private Instant lastLoginAt;

    private Instant dateAdded;

    private AccountStatus status;

    /**
     * Available actions based on current status:
     * - INVITED: [Archive]
     * - ACTIVE: [Block, Archive]
     * - BLOCKED: [Activate, Archive]
     * - ARCHIVED: [] (no actions, read-only)
     */
    private java.util.List<String> availableActions;
}

