package com.example.djerbago.services;

import com.example.djerbago.DTOs.responses.DashboardResponseDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface AdminService {
    DashboardResponseDto getDashboardStats();
    Page<Activity> getAllActivities(Pageable pageable);
    Page<Booking> getAllBookings(Pageable pageable);
    Page<WalletTransaction> getAllTransactions(Pageable pageable);
    BigDecimal getTotalCommissionEarned();
}
