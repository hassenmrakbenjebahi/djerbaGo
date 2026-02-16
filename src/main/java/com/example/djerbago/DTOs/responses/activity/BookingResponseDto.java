package com.example.djerbago.DTOs.responses.activity;

import com.example.djerbago.entities.enumirations.BookingStatus;
import com.example.djerbago.entities.enumirations.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class BookingResponseDto {
    private Long bookingId;
    private String bookingReference;
    private Long activityId;
    private String activityTitle;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime suggestedTime;
    private Integer participants;
    private Integer numberOfUnits;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
}
