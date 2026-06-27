package com.epam.edp.demo.dto.admin.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user status counts summary.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStatusCountsDTO {

    private long total;

    private long active;

    private long blocked;

    private long invited;

    private long archived;
}

