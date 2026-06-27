package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.admin.dashboard.*;

/**
 * Service interface for Admin Dashboard operations.
 * Manages Travel Agents and Admins lists.
 */
public interface AdminDashboardService {

    // =============================================
    // Travel Agents Management
    // =============================================

    /**
     * Get paginated list of Travel Agents.
     *
     * @param page           Page number (0-based)
     * @param size           Page size
     * @param includeArchived Whether to include archived users
     * @return Paginated list of travel agents
     */
    UserListResponseDTO getTravelAgents(int page, int size, boolean includeArchived);

    /**
     * Invite a new Travel Agent by email.
     *
     * @param request Contains the email to invite
     * @param adminId ID of the admin performing the action
     * @return Response with success/failure message
     */
    AdminActionResponseDTO inviteTravelAgent(InviteUserRequestDTO request, String adminId);

    /**
     * Update a Travel Agent's status (Block, Activate, Archive).
     *
     * @param userId  ID of the user to update
     * @param request Contains the action to perform
     * @param adminId ID of the admin performing the action
     * @return Response with success/failure message
     */
    AdminActionResponseDTO updateTravelAgentStatus(String userId, UpdateUserStatusRequestDTO request, String adminId);

    // =============================================
    // Admins Management
    // =============================================

    /**
     * Get paginated list of Admins.
     *
     * @param page           Page number (0-based)
     * @param size           Page size
     * @param includeArchived Whether to include archived users
     * @return Paginated list of admins
     */
    UserListResponseDTO getAdmins(int page, int size, boolean includeArchived);

    /**
     * Invite a new Admin by email.
     *
     * @param request Contains the email to invite
     * @param adminId ID of the admin performing the action
     * @return Response with success/failure message
     */
    AdminActionResponseDTO inviteAdmin(InviteUserRequestDTO request, String adminId);

    /**
     * Update an Admin's status (Block, Activate, Archive).
     *
     * @param userId  ID of the user to update
     * @param request Contains the action to perform
     * @param adminId ID of the admin performing the action
     * @return Response with success/failure message
     */
    AdminActionResponseDTO updateAdminStatus(String userId, UpdateUserStatusRequestDTO request, String adminId);

    // =============================================
    // Reports
    // =============================================

    /**
     * Get dashboard statistics for the Reports tab.
     *
     * @return Dashboard statistics
     */
    DashboardStatsDTO getDashboardStats();

    // =============================================
    // Common Operations
    // =============================================

    /**
     * Delete an invited user (who hasn't registered yet).
     *
     * @param email   Email of the invited user
     * @param adminId ID of the admin performing the action
     * @return Response with success/failure message
     */
    AdminActionResponseDTO deleteInvitedUser(String email, String adminId);
}

