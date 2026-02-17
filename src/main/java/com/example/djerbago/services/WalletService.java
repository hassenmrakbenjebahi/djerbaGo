package com.example.djerbago.services;

import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.Wallet;
import com.example.djerbago.entities.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface WalletService {
    Wallet getOrCreateWallet(Long providerId);
    void processBookingDeposit(Booking booking);
    void completeBookingPayment(Booking booking);
    void cancelBookingRefund(Booking booking);
    Page<WalletTransaction> getWalletTransactions(Long providerId, Pageable pageable);
}
