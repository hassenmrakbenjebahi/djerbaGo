package com.example.djerbago.entities;

import com.example.djerbago.entities.enumirations.PaymentMethod;
import com.example.djerbago.entities.enumirations.PaymentStatus;
import jakarta.persistence.*;

import java.util.Currency;
import java.util.Date;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long paymentId;
    private Double amount;
    private Currency currency;
    @Enumerated(EnumType.STRING)
    private PaymentMethod method;
    private PaymentStatus status;
    private String transactionId;
    private Date createdAt;
    private Date completedAt;
    @ManyToOne
    private Booking booking;

}
