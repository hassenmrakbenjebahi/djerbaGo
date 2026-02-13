package com.example.djerbago.DTOs.requests.activity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

@Data
public class BookingRequestDto {
    private Long activityId;

    private Long availabilitySlotId;

    private LocalTime suggestedTime;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Participants count is required")
    @Min(value = 1, message = "Participants must be at least 1")
    private Integer participants;

    @Min(value = 1, message = "Number of units must be at least 1")
    private Integer numberOfUnits = 1;

    private String specialRequests;
}
