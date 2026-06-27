package com.epam.edp.demo.dto.admin.dashboard;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for inviting a new user (Travel Agent or Admin).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InviteUserRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
}

