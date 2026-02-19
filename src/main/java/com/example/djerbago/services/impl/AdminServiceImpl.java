package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.responses.DashboardResponseDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.WalletTransaction;
import com.example.djerbago.entities.enumirations.BookingStatus;
import com.example.djerbago.entities.enumirations.USERROLE;
import com.example.djerbago.repositories.*;
import com.example.djerbago.services.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final BookingRepository bookingRepository;
    private final WalletTransactionRepository transactionRepository;

    @Override
    public DashboardResponseDto getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalProviders = userRepository.countByRole(USERROLE.PROVIDER);
        long totalTourists = userRepository.countByRole(USERROLE.TOURIST);
        long totalActivities = activityRepository.count();
        long totalBookings = bookingRepository.count();

        BigDecimal totalRevenue = bookingRepository.sumTotalRevenue();
        BigDecimal totalCommission = bookingRepository.sumTotalCommission();

        Map<String, Long> bookingsByStatus = new HashMap<>();
        for (BookingStatus status : BookingStatus.values()) {
            bookingsByStatus.put(status.name(), bookingRepository.countByStatus(status));
        }

        List<Object[]> commissionByMonthData = bookingRepository.getCommissionByMonth();
        Map<String, BigDecimal> earningsByMonth = commissionByMonthData.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (BigDecimal) row[1]
                ));

        return DashboardResponseDto.builder()
                .totalUsers(totalUsers)
                .totalProviders(totalProviders)
                .totalTourists(totalTourists)
                .totalActivities(totalActivities)
                .totalBookings(totalBookings)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalCommissionEarned(totalCommission != null ? totalCommission : BigDecimal.ZERO)
                .bookingsByStatus(bookingsByStatus)
                .earningsByMonth(earningsByMonth)
                .build();
    }

    @Override
    public Page<Activity> getAllActivities(Pageable pageable) {
        return activityRepository.findAll(pageable);
    }

    @Override
    public Page<Booking> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    @Override
    public Page<WalletTransaction> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAllOrderByCreatedAtDesc(pageable);
    }

    @Override
    public BigDecimal getTotalCommissionEarned() {
        BigDecimal total = bookingRepository.sumTotalCommission();
        return total != null ? total : BigDecimal.ZERO;
    }
}
