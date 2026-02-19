package com.example.djerbago.DTOs.responses;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class DashboardResponseDto {
    private long totalUsers;
    private long totalProviders;
    private long totalTourists;
    private long totalActivities;
    private long totalBookings;
    private BigDecimal totalRevenue;
    private BigDecimal totalCommissionEarned;
    private Map<String, Long> bookingsByStatus;
    private Map<String, BigDecimal> earningsByMonth;
}
