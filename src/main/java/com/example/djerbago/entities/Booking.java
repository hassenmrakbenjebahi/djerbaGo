package com.example.djerbago.entities;

import com.example.djerbago.entities.enumirations.BookingStatus;
import com.example.djerbago.entities.enumirations.PaymentStatus;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;
import jakarta.persistence.*;

import java.sql.Time;
import java.util.Date;
import java.util.Set;

@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long BookingId;
    private String bookingReference;

    private Date activityDate;
    private Time activityTime;
    private Integer participants;
    private Double totalPrice;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    private Date createdAt;
    private Date confirmedAt;
    private PaymentStatus paymentStatus;
    private String specialRequests;
    @ManyToOne
    private Tourist tourist;
    @ManyToOne
    private Activity activity;
    @ManyToOne
    private Provider provider;
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private Set<Payment> payments;
}
