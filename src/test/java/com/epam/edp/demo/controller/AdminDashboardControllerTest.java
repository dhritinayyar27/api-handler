package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.admin.dashboard.*;
import com.epam.edp.demo.entity.enums.AccountStatus;
import com.epam.edp.demo.security.JwtTokenProvider;
import com.epam.edp.demo.service.AdminDashboardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminDashboardController.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdminDashboardService adminDashboardService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private MeterRegistry meterRegistry;

    private static final String ADMIN_TOKEN = "valid-admin-token";
    private static final String ADMIN_ID = "admin-123";

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.validateToken(ADMIN_TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(ADMIN_TOKEN)).thenReturn(ADMIN_ID);
    }

    // =============================================
    // Travel Agents List Tests
    // =============================================

    @Nested
    @DisplayName("GET /api/v1/admin/dashboard/travel-agents")
    class GetTravelAgentsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return paginated list of travel agents")
        void shouldReturnTravelAgentsList() throws Exception {
            UserListResponseDTO response = createMockUserListResponse();
            when(adminDashboardService.getTravelAgents(0, 10, false)).thenReturn(response);

            mockMvc.perform(get("/api/v1/admin/dashboard/travel-agents")
                            .param("page", "0")
                            .param("size", "10")
                            .param("showArchived", "false"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.users").isArray())
                    .andExpect(jsonPath("$.currentPage").value(0))
                    .andExpect(jsonPath("$.totalElements").value(2));
        }
    }

    // =============================================
    // Invite Travel Agent Tests
    // =============================================

    @Nested
    @DisplayName("POST /api/v1/admin/dashboard/travel-agents")
    class InviteTravelAgentTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should invite a new travel agent")
        void shouldInviteTravelAgent() throws Exception {
            InviteUserRequestDTO request = new InviteUserRequestDTO("agent@example.com");
            AdminActionResponseDTO response = AdminActionResponseDTO.success(
                    "Travel Agent invited successfully",
                    null,
                    "agent@example.com"
            );

            when(adminDashboardService.inviteTravelAgent(any(), eq(ADMIN_ID))).thenReturn(response);

            mockMvc.perform(post("/api/v1/admin/dashboard/travel-agents")
                            .with(csrf())
                            .header("Authorization", "Bearer " + ADMIN_TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.email").value("agent@example.com"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return 400 for invalid email")
        void shouldReturn400ForInvalidEmail() throws Exception {
            InviteUserRequestDTO request = new InviteUserRequestDTO("invalid-email");

            mockMvc.perform(post("/api/v1/admin/dashboard/travel-agents")
                            .with(csrf())
                            .header("Authorization", "Bearer " + ADMIN_TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    // =============================================
    // Update Travel Agent Status Tests
    // =============================================

    @Nested
    @DisplayName("PATCH /api/v1/admin/dashboard/travel-agents/{userId}/status")
    class UpdateTravelAgentStatusTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should block a travel agent")
        void shouldBlockTravelAgent() throws Exception {
            UpdateUserStatusRequestDTO request = new UpdateUserStatusRequestDTO(
                    UpdateUserStatusRequestDTO.UserAction.BLOCK
            );
            AdminActionResponseDTO response = AdminActionResponseDTO.success(
                    "Travel Agent blocked successfully",
                    "user-123",
                    "agent@example.com"
            );

            when(adminDashboardService.updateTravelAgentStatus(eq("user-123"), any(), eq(ADMIN_ID)))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/v1/admin/dashboard/travel-agents/user-123/status")
                            .with(csrf())
                            .header("Authorization", "Bearer " + ADMIN_TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Travel Agent blocked successfully"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should activate a travel agent")
        void shouldActivateTravelAgent() throws Exception {
            UpdateUserStatusRequestDTO request = new UpdateUserStatusRequestDTO(
                    UpdateUserStatusRequestDTO.UserAction.ACTIVATE
            );
            AdminActionResponseDTO response = AdminActionResponseDTO.success(
                    "Travel Agent activated successfully",
                    "user-123",
                    "agent@example.com"
            );

            when(adminDashboardService.updateTravelAgentStatus(eq("user-123"), any(), eq(ADMIN_ID)))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/v1/admin/dashboard/travel-agents/user-123/status")
                            .with(csrf())
                            .header("Authorization", "Bearer " + ADMIN_TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    // =============================================
    // Admins List Tests
    // =============================================

    @Nested
    @DisplayName("GET /api/v1/admin/dashboard/admins")
    class GetAdminsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return paginated list of admins")
        void shouldReturnAdminsList() throws Exception {
            UserListResponseDTO response = createMockUserListResponse();
            when(adminDashboardService.getAdmins(0, 10, false)).thenReturn(response);

            mockMvc.perform(get("/api/v1/admin/dashboard/admins")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.users").isArray());
        }
    }

    // =============================================
    // Reports Tests
    // =============================================

    @Nested
    @DisplayName("GET /api/v1/admin/dashboard/reports")
    class GetReportsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return dashboard statistics")
        void shouldReturnDashboardStats() throws Exception {
            DashboardStatsDTO stats = DashboardStatsDTO.builder()
                    .travelAgentStats(UserStatusCountsDTO.builder()
                            .total(10).active(8).blocked(1).invited(1).archived(0).build())
                    .adminStats(UserStatusCountsDTO.builder()
                            .total(3).active(3).blocked(0).invited(0).archived(0).build())
                    .build();

            when(adminDashboardService.getDashboardStats()).thenReturn(stats);

            mockMvc.perform(get("/api/v1/admin/dashboard/reports"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.travelAgentStats.total").value(10))
                    .andExpect(jsonPath("$.adminStats.total").value(3));
        }
    }

    // =============================================
    // Helper Methods
    // =============================================

    private UserListResponseDTO createMockUserListResponse() {
        UserListItemDTO user1 = UserListItemDTO.builder()
                .id("user-1")
                .name("John Doe")
                .email("john@example.com")
                .status(AccountStatus.ACTIVE)
                .lastLoginAt(Instant.now())
                .dateAdded(Instant.now().minusSeconds(86400))
                .availableActions(List.of("BLOCK", "ARCHIVE"))
                .build();

        UserListItemDTO user2 = UserListItemDTO.builder()
                .id("user-2")
                .name("Jane Smith")
                .email("jane@example.com")
                .status(AccountStatus.BLOCKED)
                .lastLoginAt(Instant.now().minusSeconds(3600))
                .dateAdded(Instant.now().minusSeconds(172800))
                .availableActions(List.of("ACTIVATE", "ARCHIVE"))
                .build();

        return UserListResponseDTO.builder()
                .users(List.of(user1, user2))
                .currentPage(0)
                .totalPages(1)
                .totalElements(2)
                .pageSize(10)
                .hasNext(false)
                .hasPrevious(false)
                .statusCounts(UserStatusCountsDTO.builder()
                        .total(2).active(1).blocked(1).invited(0).archived(0).build())
                .build();
    }
}

