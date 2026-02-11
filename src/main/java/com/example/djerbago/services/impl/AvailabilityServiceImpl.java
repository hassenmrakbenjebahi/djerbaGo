package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.activity.CreateAvailabilitySlotDto;
import com.example.djerbago.DTOs.responses.activity.AvailabilitySlotDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.AvailabilitySlot;
import com.example.djerbago.entities.enumirations.BookingStatus;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.ActivityRepository;
import com.example.djerbago.repositories.AvailabilitySlotRepository;
import com.example.djerbago.repositories.BookingRepository;
import com.example.djerbago.services.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityServiceImpl implements AvailabilityService {

    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ActivityRepository activityRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public void addSlotsToActivity(Long activityId, List<CreateAvailabilitySlotDto> slots) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found with id: " + activityId));

        List<AvailabilitySlot> availabilitySlots = slots.stream()
                .map(dto -> AvailabilitySlot.builder()
                        .activity(activity)
                        .date(dto.getDate())
                        .startTime(dto.getStartTime())
                        .endTime(dto.getEndTime())
                        .capacity(dto.getCapacity())
                        .build())
                .collect(Collectors.toList());

        availabilitySlotRepository.saveAll(availabilitySlots);
    }

    @Override
    public List<AvailabilitySlotDto> getAvailableSlotsForActivity(Long activityId) {
        return availabilitySlotRepository.findByActivityActivityIdAndDateGreaterThanEqual(activityId, LocalDate.now())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public int calculateRemainingSpots(Long slotId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found"));

        int bookedSpots = bookingRepository.findAll().stream()
                .filter(b -> b.getAvailabilitySlot().getAvailabilitySlotId().equals(slotId))
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .mapToInt(b -> b.getParticipants())
                .sum();

        return slot.getCapacity() - bookedSpots;
    }

    private AvailabilitySlotDto mapToDto(AvailabilitySlot slot) {
        return AvailabilitySlotDto.builder()
                .id(slot.getAvailabilitySlotId())
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .capacity(slot.getCapacity())
                .remainingSpots(calculateRemainingSpots(slot.getAvailabilitySlotId()))
                .build();
    }
}
