package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.activity.CreateAvailabilitySlotDto;
import com.example.djerbago.DTOs.responses.activity.AvailabilitySlotDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.AvailabilitySlot;
import com.example.djerbago.entities.Booking;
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
                        .startTime(dto.getStartTime())
                        .endTime(dto.getEndTime())
                        .capacity(dto.getCapacity())
                        .build())
                .collect(Collectors.toList());

        availabilitySlotRepository.saveAll(availabilitySlots);
    }

    @Override
    public List<AvailabilitySlotDto> getAvailableSlotsForActivity(Long activityId) {
        return availabilitySlotRepository.findByActivityActivityId(activityId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public int calculateRemainingSpots(Long slotId, LocalDate date) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found"));

        int bookedSpots = bookingRepository.findByAvailabilitySlotAvailabilitySlotIdAndBookingDateAndStatusNot(slotId, date, BookingStatus.CANCELLED)
                .stream()
                .mapToInt(Booking::getParticipants)
                .sum();

        return slot.getCapacity() - bookedSpots;
    }

    private AvailabilitySlotDto mapToDto(AvailabilitySlot slot) {
        return AvailabilitySlotDto.builder()
                .id(slot.getAvailabilitySlotId())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .capacity(slot.getCapacity())
                .build();
    }
}
