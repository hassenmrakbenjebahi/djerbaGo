package com.example.djerbago.entities;

import jakarta.persistence.*;

import java.sql.Time;
import java.util.Date;

@Entity
public class AvailabilitySlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long AvailabilitySlotId;
    private Date date;
    private Time startTime;
    private Time endTime;
    private Integer availableSpots;
    private Integer bookedSpots;
    private Boolean isAvailable;
    @ManyToOne
    private Activity activity;
}
