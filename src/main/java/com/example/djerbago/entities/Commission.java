package com.example.djerbago.entities;

import com.example.djerbago.entities.users.Provider;
import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Commission {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long commissionId;
    private Double bookingAmount;
    private Double commissionRate;
    private Double commissionAmount;
    private Date calculatedAt;
    private Boolean isPaid;
    @OneToOne
    private Booking booking;
    @OneToOne
    private Provider provider;
}
