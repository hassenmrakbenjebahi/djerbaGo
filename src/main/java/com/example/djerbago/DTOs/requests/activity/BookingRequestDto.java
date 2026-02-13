package com.example.djerbago.DTOs.requests.activity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class BookingRequestDto {
    @NotNull(message = "Availability slot ID is required")
    private Long availabilitySlotId;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Participants count is required")
    @Min(value = 1, message = "Participants must be at least 1")
    private Integer participants;

    @Min(value = 1, message = "Number of units must be at least 1")
    private Integer numberOfUnits = 1;

    private String specialRequests;
}
