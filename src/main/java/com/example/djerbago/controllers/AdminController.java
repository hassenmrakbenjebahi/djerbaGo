package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.DashboardResponseDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.WalletTransaction;
import com.example.djerbago.entities.users.User;
import com.example.djerbago.services.AdminService;
import com.example.djerbago.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final AdminService adminService;

    // ==================== DASHBOARD & STATS ====================

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponseDto>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardStats(), "Dashboard statistics retrieved successfully"));
    }

    @GetMapping("/earnings")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalEarnings() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getTotalCommissionEarned(), "Total commission earnings retrieved successfully"));
    }

    // ==================== USER MANAGEMENT ====================

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<Void>> toggleUserStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.success("User status updated successfully"));
    }

    // ==================== ACTIVITY MANAGEMENT ====================

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<Page<Activity>>> getAllActivities(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllActivities(pageable), "Activities retrieved successfully"));
    }

    // ==================== BOOKING MANAGEMENT ====================

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<Page<Booking>>> getAllBookings(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllBookings(pageable), "All bookings retrieved successfully"));
    }

    // ==================== TRANSACTION MANAGEMENT ====================

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Page<WalletTransaction>>> getAllTransactions(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllTransactions(pageable), "Transactions retrieved successfully"));
    }
}
