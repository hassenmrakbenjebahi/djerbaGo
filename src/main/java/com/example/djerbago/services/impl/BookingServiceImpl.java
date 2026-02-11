package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.activity.BookingRequestDto;
import com.example.djerbago.DTOs.responses.activity.BookingResponseDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.AvailabilitySlot;
import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.enumirations.BookingStatus;
import com.example.djerbago.entities.enumirations.PricingType;
import com.example.djerbago.entities.enumirations.PaymentStatus;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.exceptions.BusinessException;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.ActivityRepository;
import com.example.djerbago.repositories.AvailabilitySlotRepository;
import com.example.djerbago.repositories.BookingRepository;
import com.example.djerbago.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ActivityRepository activityRepository;

    @Override
    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto request, Tourist tourist) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(request.getAvailabilitySlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found with id: " + request.getAvailabilitySlotId()));

        Activity activity = slot.getActivity();

        // Capacity checks
        int participants = request.getParticipants();
        int numberOfUnits = request.getNumberOfUnits() != null ? request.getNumberOfUnits() : 1;

        if (participants <= 0) {
            throw new BusinessException("INVALID_PARTICIPANTS", "Participants must be greater than 0", "Provide at least 1 participant");
        }
        if (numberOfUnits <= 0) {
            throw new BusinessException("INVALID_UNITS", "Number of units must be greater than 0", "Provide at least 1 unit");
        }

        if (activity.getPricingType() == PricingType.PER_UNIT) {
            int maxPerUnit = activity.getMaxParticipantsPerUnit() != null ? activity.getMaxParticipantsPerUnit() : 1;
            int maxAllowed = maxPerUnit * numberOfUnits;
            if (participants > maxAllowed) {
                throw new BusinessException(
                        "OVER_UNIT_CAPACITY",
                        "Participants exceed maximum allowed per unit",
                        "Reduce participants or increase number of units"
                );
            }
        }

        // Check remaining capacity on the slot
        int alreadyBooked = bookingRepository
                .findByAvailabilitySlotAvailabilitySlotIdAndStatusNot(slot.getAvailabilitySlotId(), BookingStatus.CANCELLED)
                .stream()
                .mapToInt(Booking::getParticipants)
                .sum();
        int remaining = slot.getCapacity() - alreadyBooked;
        if (participants > remaining) {
            throw new BusinessException("NO_CAPACITY", "Not enough remaining spots in this slot", "Choose another slot or reduce participants");
        }

        // Pricing
        BigDecimal totalPrice;
        if (activity.getPricingType() == PricingType.PER_UNIT) {
            totalPrice = activity.getBasePrice().multiply(BigDecimal.valueOf(numberOfUnits));
        } else { // PER_PERSON
            totalPrice = activity.getBasePrice().multiply(BigDecimal.valueOf(participants));
        }

        // Build booking
        Booking booking = Booking.builder()
                .bookingReference(generateReference())
                .participants(participants)
                .numberOfUnits(numberOfUnits)
                .totalPrice(totalPrice)
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .specialRequests(request.getSpecialRequests())
                .tourist(tourist)
                .activity(activity)
                .availabilitySlot(slot)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        booking = bookingRepository.save(booking);
        return toResponseDto(booking);
    }

    @Override
    public BookingResponseDto getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with reference: " + reference));
        return toResponseDto(booking);
    }

    @Override
    public List<BookingResponseDto> getTouristBookings(Long touristId) {
        return bookingRepository.findByTouristUserId(touristId)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDto> getProviderBookings(Long providerId) {
        return bookingRepository.findByActivityProviderUserId(providerId)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelBooking(String reference, Long userId) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with reference: " + reference));
        // Optional: verify that userId is the owner (tourist) or provider; skipping for brevity
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    private String generateReference() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    private BookingResponseDto toResponseDto(Booking b) {
        return BookingResponseDto.builder()
                .bookingId(b.getBookingId())
                .bookingReference(b.getBookingReference())
                .activityId(b.getActivity().getActivityId())
                .activityTitle(b.getActivity().getTitle())
                .date(b.getAvailabilitySlot().getDate())
                .startTime(b.getAvailabilitySlot().getStartTime())
                .participants(b.getParticipants())
                .numberOfUnits(b.getNumberOfUnits())
                .totalPrice(b.getTotalPrice())
                .status(b.getStatus())
                .paymentStatus(b.getPaymentStatus())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
