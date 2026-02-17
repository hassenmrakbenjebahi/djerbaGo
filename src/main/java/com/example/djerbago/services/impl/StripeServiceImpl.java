package com.example.djerbago.services.impl;

import com.example.djerbago.entities.Booking;
import com.example.djerbago.services.StripeService;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class StripeServiceImpl implements StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    @Override
    public Session createCheckoutSession(Booking booking) throws Exception {
        // Convert deposit amount to cents for Stripe
        long amountInCents = booking.getDepositAmount().multiply(new BigDecimal("100")).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/bookings/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendUrl + "/bookings/cancel")
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency(booking.getActivity().getCurrency().toLowerCase())
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Deposit for " + booking.getActivity().getTitle())
                                                                .setDescription("Booking Reference: " + booking.getBookingReference())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .setClientReferenceId(booking.getBookingReference())
                .setCustomerEmail(booking.getTourist().getEmail())
                .build();

        return Session.create(params);
    }
}
