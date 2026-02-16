package com.example.djerbago.services;

import com.example.djerbago.entities.Booking;
import com.stripe.model.checkout.Session;

public interface StripeService {
    Session createCheckoutSession(Booking booking) throws Exception;
}
