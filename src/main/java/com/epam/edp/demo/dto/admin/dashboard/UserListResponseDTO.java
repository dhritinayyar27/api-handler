package com.epam.edp.demo.dto.admin.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated response DTO for user lists in admin dashboard.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserListResponseDTO {

    private List<UserListItemDTO> users;

    private int currentPage;

    private int totalPages;

    private long totalElements;

    private int pageSize;

    private boolean hasNext;

    private boolean hasPrevious;

    /**
     * Summary counts for quick reference.
     */
    private UserStatusCountsDTO statusCounts;
}

