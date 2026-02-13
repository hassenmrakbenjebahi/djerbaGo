package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.activity.CreateAvailabilitySlotDto;
import com.example.djerbago.DTOs.responses.activity.AvailabilitySlotDto;

import java.time.LocalDate;
import java.util.List;

public interface AvailabilityService {
    void addSlotsToActivity(Long activityId, List<CreateAvailabilitySlotDto> slots);
    List<AvailabilitySlotDto> getAvailableSlotsForActivity(Long activityId);
    int calculateRemainingSpots(Long slotId, LocalDate date);
}
