package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.admin.dashboard.*;
import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.security.JwtTokenProvider;
import com.epam.edp.demo.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Admin Dashboard operations.
 * All endpoints require ADMIN role.
 *
 * Tabs:
 * 1. Travel Agents List - Manage Travel Agents
 * 2. Admins List - Manage Admins
 * 3. Reports - Dashboard statistics
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Admin dashboard for managing Travel Agents, Admins, and viewing reports")
@SecurityRequirement(name = "Bearer")
public class AdminDashboardController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AdminDashboardService adminDashboardService;
    private final JwtTokenProvider jwtTokenProvider;

    // =============================================
    // Travel Agents Management
    // =============================================

    @Operation(summary = "Get Travel Agents list",
               description = "Get paginated list of Travel Agents with status counts")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @GetMapping("/travel-agents")
    public ResponseEntity<UserListResponseDTO> getTravelAgents(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Include archived users")
            @RequestParam(name = "showArchived", defaultValue = "false") boolean includeArchived) {

        log.debug("admin.dashboard.travel_agents.list page={} size={} includeArchived={}",
                  page, size, includeArchived);
        UserListResponseDTO response = adminDashboardService.getTravelAgents(page, size, includeArchived);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Invite a new Travel Agent",
               description = "Add a new Travel Agent email to the invitation list")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Travel Agent invited successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid email or email already exists"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @PostMapping("/travel-agents")
    public ResponseEntity<AdminActionResponseDTO> inviteTravelAgent(
            @Valid @RequestBody InviteUserRequestDTO request,
            @RequestHeader("Authorization") String authorizationHeader) {

        String adminId = extractUserId(authorizationHeader);
        log.info("admin.dashboard.travel_agent.invite email={} adminId={}", request.getEmail(), adminId);
        AdminActionResponseDTO response = adminDashboardService.inviteTravelAgent(request, adminId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update Travel Agent status",
               description = "Block, Activate, or Archive a Travel Agent")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid action or user not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @PatchMapping("/travel-agents/{userId}/status")
    public ResponseEntity<AdminActionResponseDTO> updateTravelAgentStatus(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserStatusRequestDTO request,
            @RequestHeader("Authorization") String authorizationHeader) {

        String adminId = extractUserId(authorizationHeader);
        log.info("admin.dashboard.travel_agent.status_update userId={} action={} adminId={}",
                 userId, request.getAction(), adminId);
        AdminActionResponseDTO response = adminDashboardService.updateTravelAgentStatus(userId, request, adminId);
        return ResponseEntity.ok(response);
    }

    // =============================================
    // Admins Management
    // =============================================

    @Operation(summary = "Get Admins list",
               description = "Get paginated list of Admins with status counts")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @GetMapping("/admins")
    public ResponseEntity<UserListResponseDTO> getAdmins(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Include archived users")
            @RequestParam(name = "showArchived", defaultValue = "false") boolean includeArchived) {

        log.debug("admin.dashboard.admins.list page={} size={} includeArchived={}",
                  page, size, includeArchived);
        UserListResponseDTO response = adminDashboardService.getAdmins(page, size, includeArchived);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Invite a new Admin",
               description = "Add a new Admin email to the invitation list")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Admin invited successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid email or email already exists"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @PostMapping("/admins")
    public ResponseEntity<AdminActionResponseDTO> inviteAdmin(
            @Valid @RequestBody InviteUserRequestDTO request,
            @RequestHeader("Authorization") String authorizationHeader) {

        String adminId = extractUserId(authorizationHeader);
        log.info("admin.dashboard.admin.invite email={} adminId={}", request.getEmail(), adminId);
        AdminActionResponseDTO response = adminDashboardService.inviteAdmin(request, adminId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update Admin status",
               description = "Block, Activate, or Archive an Admin")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid action or user not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @PatchMapping("/admins/{userId}/status")
    public ResponseEntity<AdminActionResponseDTO> updateAdminStatus(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserStatusRequestDTO request,
            @RequestHeader("Authorization") String authorizationHeader) {

        String adminId = extractUserId(authorizationHeader);
        log.info("admin.dashboard.admin.status_update userId={} action={} adminId={}",
                 userId, request.getAction(), adminId);
        AdminActionResponseDTO response = adminDashboardService.updateAdminStatus(userId, request, adminId);
        return ResponseEntity.ok(response);
    }

    // =============================================
    // Reports
    // =============================================

    @Operation(summary = "Get dashboard statistics",
               description = "Get statistics for Travel Agents, Admins, Bookings, and Tours")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @GetMapping("/reports")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        log.debug("admin.dashboard.reports.stats");
        DashboardStatsDTO response = adminDashboardService.getDashboardStats();
        return ResponseEntity.ok(response);
    }

    // =============================================
    // Invited Users Management
    // =============================================

    @Operation(summary = "Delete an invited user",
               description = "Remove an invited user who hasn't registered yet")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invited user removed successfully"),
        @ApiResponse(responseCode = "400", description = "Invited user not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @DeleteMapping("/invited-users")
    public ResponseEntity<AdminActionResponseDTO> deleteInvitedUser(
            @Parameter(description = "Email of the invited user")
            @RequestParam String email,
            @RequestHeader("Authorization") String authorizationHeader) {

        String adminId = extractUserId(authorizationHeader);
        log.info("admin.dashboard.invited_user.delete email={} adminId={}", email, adminId);
        AdminActionResponseDTO response = adminDashboardService.deleteInvitedUser(email, adminId);
        return ResponseEntity.ok(response);
    }

    // =============================================
    // Private Helpers
    // =============================================

    private String extractUserId(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            throw new UnauthorizedException("Valid authentication token required");
        }
        return jwtTokenProvider.getUserIdFromToken(token);
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            return authorizationHeader.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}

