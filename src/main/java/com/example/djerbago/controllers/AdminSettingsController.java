package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.services.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/settings")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminSettingsController {

    private final SystemSettingService systemSettingService;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getRates() {
        Map<String, BigDecimal> rates = new HashMap<>();
        rates.put("depositRate", systemSettingService.getDepositRate());
        rates.put("commissionRate", systemSettingService.getCommissionRate());
        return ResponseEntity.ok(ApiResponse.success(rates, "Current platform rates retrieved"));
    }

    @PutMapping("/deposit-rate")
    public ResponseEntity<ApiResponse<Void>> updateDepositRate(@RequestParam BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Rate must be between 0 and 1", (com.example.djerbago.DTOs.responses.ApiError) null));
        }
        systemSettingService.updateDepositRate(rate);
        return ResponseEntity.ok(ApiResponse.success("Deposit rate updated to " + rate));
    }

    @PutMapping("/commission-rate")
    public ResponseEntity<ApiResponse<Void>> updateCommissionRate(@RequestParam BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Rate must be between 0 and 1", (com.example.djerbago.DTOs.responses.ApiError) null));
        }
        systemSettingService.updateCommissionRate(rate);
        return ResponseEntity.ok(ApiResponse.success("Commission rate updated to " + rate));
    }
}
