package com.example.djerbago.DTOs.responses.activity;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class AvailabilitySlotDto {
    private Long id;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer capacity;
    private Integer remainingSpots;
}
