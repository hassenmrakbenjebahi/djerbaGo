package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.SecurityUtil;
import com.example.djerbago.entities.Wallet;
import com.example.djerbago.entities.WalletTransaction;
import com.example.djerbago.services.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Wallet>> getMyWallet() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Wallet wallet = walletService.getOrCreateWallet(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(wallet, "Wallet retrieved successfully"));
    }

    @GetMapping("/my/transactions")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Page<WalletTransaction>>> getMyTransactions(Pageable pageable) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Page<WalletTransaction> transactions = walletService.getWalletTransactions(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Wallet transactions retrieved successfully"));
    }
}
