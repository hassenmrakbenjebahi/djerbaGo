package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.enumirations.PaymentStatus;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.BookingRepository;
import com.example.djerbago.services.PayPalService;
import com.example.djerbago.services.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/payments/paypal")
@RequiredArgsConstructor
public class PayPalController {

    private final PayPalService payPalService;
    private final BookingRepository bookingRepository;
    private final WalletService walletService;

    @PostMapping("/checkout/{bookingReference}")
    public ResponseEntity<ApiResponse<Map<String, String>>> createPayPalOrder(
            @PathVariable String bookingReference,
            @RequestParam String returnUrl,
            @RequestParam String cancelUrl
    ) throws Exception {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking with reference " + bookingReference + " not found"));

        BigDecimal amount = booking.getDepositAmount();
        String currency = "EUR"; // from Booking/Payment if multi-currency is enabled

        PayPalService.CreateOrderResponse resp = payPalService.createOrder(
                booking.getBookingReference(), amount, currency, returnUrl, cancelUrl);

        String approvalUrl = PayPalService.findApprovalUrl(resp);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "orderId", resp.id(),
                        "approvalUrl", approvalUrl
                ),
                "PayPal order created"
        ));
    }

    @PostMapping("/capture/{orderId}")
    public ResponseEntity<ApiResponse<String>> capturePayPalOrder(@PathVariable String orderId) throws Exception {
        PayPalService.CaptureOrderResponse capture = payPalService.captureOrder(orderId);
        // We passed bookingReference as reference_id when creating the order
        String bookingReference = capture.purchaseUnits() != null && !capture.purchaseUnits().isEmpty()
                ? capture.purchaseUnits().get(0).referenceId()
                : null;

        if (bookingReference != null) {
            Booking booking = bookingRepository.findByBookingReference(bookingReference)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking with reference " + bookingReference + " not found"));

            if (booking.getPaymentStatus() == PaymentStatus.PENDING) {
                booking.setPaymentStatus(PaymentStatus.COMPLETED);
                bookingRepository.save(booking);
                walletService.processBookingDeposit(booking);
            }
        }

        return ResponseEntity.ok(ApiResponse.success("PayPal payment captured successfully"));
    }
}
