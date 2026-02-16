package com.example.djerbago.services.impl;

import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.Wallet;
import com.example.djerbago.entities.WalletTransaction;
import com.example.djerbago.entities.enumirations.TransactionType;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.repositories.WalletRepository;
import com.example.djerbago.repositories.WalletTransactionRepository;
import com.example.djerbago.services.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final ProviderRepository providerRepository;

    @Override
    @Transactional
    public Wallet getOrCreateWallet(Long providerId) {
        return walletRepository.findByProviderUserId(providerId)
                .orElseGet(() -> {
                    Provider provider = providerRepository.findById(providerId)
                            .orElseThrow(() -> new ResourceNotFoundException("Provider", providerId));
                    Wallet wallet = Wallet.builder()
                            .provider(provider)
                            .pendingBalance(BigDecimal.ZERO)
                            .availableBalance(BigDecimal.ZERO)
                            .totalWithdrawn(BigDecimal.ZERO)
                            .currency("EUR")
                            .updatedAt(LocalDateTime.now())
                            .build();
                    return walletRepository.save(wallet);
                });
    }

    @Override
    @Transactional
    public void processBookingDeposit(Booking booking) {
        Wallet wallet = getOrCreateWallet(booking.getActivity().getProvider().getUserId());
        
        // The deposit amount paid by tourist via Stripe
        BigDecimal deposit = booking.getDepositAmount();
        // The commission taken by the platform from the total price
        BigDecimal commission = booking.getPlatformCommissionAmount();
        
        // Net amount added to provider's pending balance: deposit - commission
        // Note: commission can be larger than deposit if deposit is only 10% and commission is 15%
        // But usually, deposit >= commission to ensure platform gets its cut upfront.
        BigDecimal netDeposit = deposit.subtract(commission);

        wallet.setPendingBalance(wallet.getPendingBalance().add(netDeposit));
        walletRepository.save(wallet);

        // Record Deposit Transaction
        WalletTransaction depositTx = WalletTransaction.builder()
                .wallet(wallet)
                .amount(deposit)
                .type(TransactionType.DEPOSIT_RECEIVED)
                .description("Deposit received for booking: " + booking.getBookingReference())
                .referenceId(booking.getBookingReference())
                .build();
        transactionRepository.save(depositTx);

        // Record Commission Transaction
        WalletTransaction commissionTx = WalletTransaction.builder()
                .wallet(wallet)
                .amount(commission.negate())
                .type(TransactionType.BOOKING_COMMISSION)
                .description("Platform commission for booking: " + booking.getBookingReference())
                .referenceId(booking.getBookingReference())
                .build();
        transactionRepository.save(commissionTx);
    }

    @Override
    @Transactional
    public void completeBookingPayment(Booking booking) {
        Wallet wallet = getOrCreateWallet(booking.getActivity().getProvider().getUserId());
        
        // Calculate what was already in pending (net deposit)
        BigDecimal netDeposit = booking.getDepositAmount().subtract(booking.getPlatformCommissionAmount());
        
        // Move pending to available
        wallet.setPendingBalance(wallet.getPendingBalance().subtract(netDeposit));
        
        // Total net for provider is totalPrice - commission
        BigDecimal totalNet = booking.getTotalPrice().subtract(booking.getPlatformCommissionAmount());
        
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(totalNet));
        walletRepository.save(wallet);

        WalletTransaction payoutTx = WalletTransaction.builder()
                .wallet(wallet)
                .amount(totalNet)
                .type(TransactionType.ACTIVITY_PAYOUT)
                .description("Full payout for completed activity: " + booking.getBookingReference())
                .referenceId(booking.getBookingReference())
                .build();
        transactionRepository.save(payoutTx);
    }

    @Override
    @Transactional
    public void cancelBookingRefund(Booking booking) {
        // Handle refunds logic if applicable (usually deposits are non-refundable in this model)
        // This would involve reversing the pending balance if it hasn't been completed yet.
    }

    @Override
    public Page<WalletTransaction> getWalletTransactions(Long providerId, Pageable pageable) {
        Wallet wallet = getOrCreateWallet(providerId);
        return transactionRepository.findByWalletWalletId(wallet.getWalletId(), pageable);
    }
}
