package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.BookingRepository;
import com.example.djerbago.services.StripeService;
import com.example.djerbago.services.WalletService;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripeService stripeService;
    private final BookingRepository bookingRepository;
    private final WalletService walletService;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    @PostMapping("/checkout/{bookingReference}")
    public ResponseEntity<ApiResponse<String>> createCheckoutSession(@PathVariable String bookingReference) throws Exception {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking with reference " + bookingReference + " not found"));

        Session session = stripeService.createCheckoutSession(booking);
        return ResponseEntity.ok(ApiResponse.success(session.getUrl(), "Checkout session created"));
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        
        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook Error: " + e.getMessage());
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if (session != null) {
                handleSuccessfulPayment(session);
            }
        }

        return ResponseEntity.ok("Success");
    }

    private void handleSuccessfulPayment(Session session) {
        String bookingReference = session.getClientReferenceId();
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElse(null);

        if (booking != null && booking.getPaymentStatus() == com.example.djerbago.entities.enumirations.PaymentStatus.PENDING) {
            booking.setPaymentStatus(com.example.djerbago.entities.enumirations.PaymentStatus.COMPLETED);
            bookingRepository.save(booking);
            
            // Process the financial logic in the wallet
            walletService.processBookingDeposit(booking);
        }
    }
}
