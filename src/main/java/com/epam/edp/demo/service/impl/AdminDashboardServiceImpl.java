package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.admin.dashboard.*;
import com.epam.edp.demo.entity.InvitedUser;
import com.epam.edp.demo.entity.User;
import com.epam.edp.demo.entity.enums.AccountStatus;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.InvitedUserRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.AdminDashboardService;
import com.epam.edp.demo.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of AdminDashboardService.
 * Handles all admin dashboard operations including user management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final String ROLE_TRAVEL_AGENT = "TRAVEL_AGENT";
    private static final String ROLE_ADMIN = "ADMIN";

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    private final UserRepository userRepository;
    private final InvitedUserRepository invitedUserRepository;
    private final BookingRepository bookingRepository;
    private final TourRepository tourRepository;
    private final EmailService emailService;

    // =============================================
    // Travel Agents Management (uses 'users' collection with role=TRAVEL_AGENT)
    // =============================================

    @Override
    public UserListResponseDTO getTravelAgents(int page, int size, boolean includeArchived) {
        // Travel Agents are stored in 'users' collection with role=TRAVEL_AGENT
        return getUserList(ROLE_TRAVEL_AGENT, page, size, includeArchived);
    }

    @Override
    @Transactional
    public AdminActionResponseDTO inviteTravelAgent(InviteUserRequestDTO request, String adminId) {
        return inviteUser(request.getEmail(), ROLE_TRAVEL_AGENT, adminId);
    }

    @Override
    @Transactional
    public AdminActionResponseDTO updateTravelAgentStatus(String agentId, UpdateUserStatusRequestDTO request, String adminId) {
        // Travel Agents are stored in 'users' collection with role=TRAVEL_AGENT
        return updateUserStatus(agentId, request.getAction(), ROLE_TRAVEL_AGENT, adminId);
    }

    // =============================================
    // Admins Management
    // =============================================

    @Override
    public UserListResponseDTO getAdmins(int page, int size, boolean includeArchived) {
        return getUserList(ROLE_ADMIN, page, size, includeArchived);
    }

    @Override
    @Transactional
    public AdminActionResponseDTO inviteAdmin(InviteUserRequestDTO request, String adminId) {
        return inviteUser(request.getEmail(), ROLE_ADMIN, adminId);
    }

    @Override
    @Transactional
    public AdminActionResponseDTO updateAdminStatus(String userId, UpdateUserStatusRequestDTO request, String adminId) {
        // Prevent admin from archiving themselves
        if (userId.equals(adminId) && request.getAction() == UpdateUserStatusRequestDTO.UserAction.ARCHIVE) {
            throw new BadRequestException("Cannot archive your own account");
        }
        if (userId.equals(adminId) && request.getAction() == UpdateUserStatusRequestDTO.UserAction.BLOCK) {
            throw new BadRequestException("Cannot block your own account");
        }
        return updateUserStatus(userId, request.getAction(), ROLE_ADMIN, adminId);
    }

    // =============================================
    // Reports
    // =============================================

    @Override
    public DashboardStatsDTO getDashboardStats() {
        return DashboardStatsDTO.builder()
                .travelAgentStats(getStatusCounts(ROLE_TRAVEL_AGENT))
                .adminStats(getStatusCounts(ROLE_ADMIN))
                .bookingStats(getBookingStats())
                .tourStats(getTourStats())
                .build();
    }

    // =============================================
    // Common Operations
    // =============================================

    @Override
    @Transactional
    public AdminActionResponseDTO deleteInvitedUser(String email, String adminId) {
        if (!invitedUserRepository.existsByEmail(email)) {
            throw new BadRequestException("Invited user not found with email: " + email);
        }

        invitedUserRepository.deleteByEmail(email);
        log.info("admin.dashboard.invited_user.deleted email={} deletedBy={}", email, adminId);

        return AdminActionResponseDTO.success(
                "Invited user removed successfully",
                null,
                email
        );
    }

    // =============================================
    // Private Helper Methods
    // =============================================

    private UserListResponseDTO getUserList(String role, int page, int size, boolean includeArchived) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<User> userPage;
        if (includeArchived) {
            userPage = userRepository.findByRole(role, pageable);
        } else {
            userPage = userRepository.findByRoleAndAccountStatusNot(role, AccountStatus.ARCHIVED, pageable);
        }

        List<UserListItemDTO> userList = new ArrayList<>();

        // Add registered users
        userList.addAll(userPage.getContent().stream()
                .map(this::toUserListItemDTO)
                .collect(Collectors.toList()));

        // Add invited users for this role (not yet registered)
        List<InvitedUser> invitedUsers = invitedUserRepository.findByRole(role);
        userList.addAll(invitedUsers.stream()
                .map(this::toUserListItemDTOFromInvited)
                .collect(Collectors.toList()));

        // Sort by createdAt descending (handle null timestamps)
        userList.sort((a, b) -> {
            Instant aTime = a.getDateAdded();
            Instant bTime = b.getDateAdded();
            // Handle null values: treat null as oldest (sort to end)
            if (aTime == null && bTime == null) return 0;
            if (aTime == null) return 1;  // a is null, put it after b
            if (bTime == null) return -1; // b is null, put it after a
            return bTime.compareTo(aTime); // both non-null, sort descending
        });

        // Apply pagination manually since we're combining two sources
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, userList.size());
        List<UserListItemDTO> paginatedList = userList.subList(fromIndex, Math.max(fromIndex, toIndex));

        // Get status counts
        UserStatusCountsDTO statusCounts = getStatusCounts(role);

        return UserListResponseDTO.builder()
                .users(paginatedList)
                .currentPage(page)
                .totalPages((int) Math.ceil((double) userList.size() / size))
                .totalElements(userList.size())
                .pageSize(size)
                .hasNext(toIndex < userList.size())
                .hasPrevious(page > 0)
                .statusCounts(statusCounts)
                .build();
    }

    private AdminActionResponseDTO inviteUser(String email, String role, String adminId) {
        // Normalize email to lowercase for consistency
        String normalizedEmail = email.toLowerCase();
        
        // Check if email already exists as a registered user
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("User with this email already exists");
        }

        // Check if email already invited
        if (invitedUserRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("User with this email has already been invited");
        }

        // Create invitation
        String invitationToken = UUID.randomUUID().toString();
        InvitedUser invitedUser = InvitedUser.builder()
                .email(normalizedEmail)
                .role(role)
                .invitedBy(adminId)
                .invitationToken(invitationToken)
                .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS)) // 7 days expiry
                .createdAt(Instant.now())
                .build();

        invitedUserRepository.save(invitedUser);

        // Send invitation email
        try {
            sendInvitationEmail(normalizedEmail, role, invitationToken);
        } catch (Exception e) {
            log.error("Failed to send invitation email to {}: {}", normalizedEmail, e.getMessage());
            // Don't fail the invitation if email fails
        }

        String roleDisplay = ROLE_TRAVEL_AGENT.equals(role) ? "Travel Agent" : "Admin";
        log.info("admin.dashboard.user.invited email={} role={} invitedBy={}", normalizedEmail, role, adminId);

        return AdminActionResponseDTO.success(
                roleDisplay + " invited successfully. Invitation email sent to " + normalizedEmail,
                null,
                email
        );
    }

    private AdminActionResponseDTO updateUserStatus(String userId, UpdateUserStatusRequestDTO.UserAction action, String expectedRole, String adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));

        // Verify user has the expected role
        if (!expectedRole.equals(user.getRole())) {
            throw new BadRequestException("User is not a " + getRoleDisplay(expectedRole));
        }

        AccountStatus currentStatus = user.getAccountStatus();
        AccountStatus newStatus;
        String actionMessage;

        switch (action) {
            case BLOCK:
                if (currentStatus == AccountStatus.ARCHIVED) {
                    throw new BadRequestException("Cannot block an archived user");
                }
                if (currentStatus == AccountStatus.BLOCKED) {
                    throw new BadRequestException("User is already blocked");
                }
                newStatus = AccountStatus.BLOCKED;
                actionMessage = "blocked";
                break;

            case ACTIVATE:
                if (currentStatus == AccountStatus.ARCHIVED) {
                    throw new BadRequestException("Cannot activate an archived user. Archived users cannot be restored.");
                }
                if (currentStatus == AccountStatus.ACTIVE) {
                    throw new BadRequestException("User is already active");
                }
                newStatus = AccountStatus.ACTIVE;
                actionMessage = "activated";
                break;

            case ARCHIVE:
                if (currentStatus == AccountStatus.ARCHIVED) {
                    throw new BadRequestException("User is already archived");
                }
                newStatus = AccountStatus.ARCHIVED;
                actionMessage = "archived";
                break;

            case UNARCHIVE:
                if (currentStatus != AccountStatus.ARCHIVED) {
                    throw new BadRequestException("User is not archived");
                }
                newStatus = AccountStatus.ACTIVE;
                actionMessage = "unarchived";
                break;

            default:
                throw new BadRequestException("Invalid action");
        }

        user.setAccountStatus(newStatus);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        String roleDisplay = getRoleDisplay(expectedRole);
        log.info("admin.dashboard.user.status_updated userId={} role={} action={} performedBy={}",
                userId, expectedRole, action, adminId);

        return AdminActionResponseDTO.success(
                roleDisplay + " " + actionMessage + " successfully",
                userId,
                user.getEmail()
        );
    }

    private UserListItemDTO toUserListItemDTO(User user) {
        List<String> availableActions = getAvailableActions(user.getAccountStatus());

        String name = user.getFirstName() != null && user.getLastName() != null
                ? user.getFirstName() + " " + user.getLastName()
                : user.getEmail();

        return UserListItemDTO.builder()
                .id(user.getId())
                .name(name)
                .email(user.getEmail())
                .lastLoginAt(user.getLastLoginAt())
                .dateAdded(user.getCreatedAt() != null ? user.getCreatedAt() : Instant.now())
                .status(user.getAccountStatus())
                .availableActions(availableActions)
                .build();
    }

    private UserListItemDTO toUserListItemDTOFromInvited(InvitedUser invitedUser) {
        List<String> availableActions = List.of("ARCHIVE");

        return UserListItemDTO.builder()
                .id(invitedUser.getId())
                .name(invitedUser.getEmail())
                .email(invitedUser.getEmail())
                .lastLoginAt(null)
                .dateAdded(invitedUser.getCreatedAt() != null ? invitedUser.getCreatedAt() : Instant.now())
                .status(AccountStatus.INVITED)
                .availableActions(availableActions)
                .build();
    }

    private List<String> getAvailableActions(AccountStatus status) {
        switch (status) {
            case INVITED:
                return List.of("ARCHIVE");
            case ACTIVE:
                return List.of("BLOCK", "ARCHIVE");
            case BLOCKED:
                return List.of("ACTIVATE", "ARCHIVE");
            case ARCHIVED:
                return List.of("UNARCHIVE");
            default:
                return List.of();
        }
    }

    private UserStatusCountsDTO getStatusCounts(String role) {
        long total = userRepository.countByRole(role);
        long active = userRepository.countByRoleAndAccountStatus(role, AccountStatus.ACTIVE);
        long blocked = userRepository.countByRoleAndAccountStatus(role, AccountStatus.BLOCKED);
        long archived = userRepository.countByRoleAndAccountStatus(role, AccountStatus.ARCHIVED);

        // Count invited users from InvitedUser collection
        long invited = invitedUserRepository.findAll().stream()
                .filter(u -> role.equals(u.getRole()))
                .count();

        return UserStatusCountsDTO.builder()
                .total(total + invited)
                .active(active)
                .blocked(blocked)
                .invited(invited)
                .archived(archived)
                .build();
    }


    private DashboardStatsDTO.BookingStatsDTO getBookingStats() {
        // Get booking counts - this depends on your Booking entity structure
        long total = bookingRepository.count();
        // Add more specific counts based on booking status if available
        return DashboardStatsDTO.BookingStatsDTO.builder()
                .totalBookings(total)
                .pendingBookings(0) // Implement based on your booking status field
                .confirmedBookings(0)
                .cancelledBookings(0)
                .completedBookings(0)
                .build();
    }

    private DashboardStatsDTO.TourStatsDTO getTourStats() {
        long totalTours = tourRepository.count();
        return DashboardStatsDTO.TourStatsDTO.builder()
                .totalTours(totalTours)
                .activeTours(totalTours) // Implement based on your tour status
                .upcomingTourInstances(0)
                .build();
    }

    private void sendInvitationEmail(String email, String role, String invitationToken) {
        String roleDisplay = getRoleDisplay(role);
        String subject = "You've been invited to join as " + roleDisplay;
        String registrationLink = frontendUrl + "/register?token=" + invitationToken;
        String body = String.format(
                "Hello,\n\n" +
                "You have been invited to join our Travel Booking Platform as a %s.\n\n" +
                "Please click the link below to complete your registration:\n" +
                "%s\n\n" +
                "This invitation will expire in 7 days.\n\n" +
                "Best regards,\n" +
                "Travel Booking Platform Team",
                roleDisplay, registrationLink
        );

        emailService.sendEmail(email, subject, body);
    }

    private String getRoleDisplay(String role) {
        return ROLE_TRAVEL_AGENT.equals(role) ? "Travel Agent" : "Admin";
    }
}

