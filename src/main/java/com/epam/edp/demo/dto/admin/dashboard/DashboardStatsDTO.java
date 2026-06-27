package com.epam.edp.demo.dto.admin.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for dashboard statistics/reports.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsDTO {

    // Travel Agents Statistics
    private UserStatusCountsDTO travelAgentStats;

    // Admins Statistics
    private UserStatusCountsDTO adminStats;

    // Booking Statistics
    private BookingStatsDTO bookingStats;

    // Tour Statistics
    private TourStatsDTO tourStats;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BookingStatsDTO {
        private long totalBookings;
        private long pendingBookings;
        private long confirmedBookings;
        private long cancelledBookings;
        private long completedBookings;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TourStatsDTO {
        private long totalTours;
        private long activeTours;
        private long upcomingTourInstances;
    }
}

