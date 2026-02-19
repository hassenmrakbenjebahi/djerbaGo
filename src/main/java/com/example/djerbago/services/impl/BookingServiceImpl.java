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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ActivityRepository activityRepository;
    private final com.example.djerbago.services.WalletService walletService;
    private final com.example.djerbago.services.SystemSettingService systemSettingService;


    @Override
    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto request, Tourist tourist) {
        // 1. Business Validation: Date must be in the future
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new BusinessException("INVALID_DATE", "Cannot book for a past date", "Choose a future date");
        }

        AvailabilitySlot slot = null;
        Activity activity;

        if (request.getAvailabilitySlotId() != null) {
            // 2. Fetch with Pessimistic Lock to prevent race conditions during capacity check
            slot = availabilitySlotRepository.findByIdWithLock(request.getAvailabilitySlotId())
                    .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found with id: " + request.getAvailabilitySlotId()));
            activity = slot.getActivity();
        } else if (request.getSuggestedTime() != null) {
            if (request.getActivityId() == null) {
                throw new BusinessException("MISSING_ACTIVITY", "Activity ID is required when suggesting a time", "Provide activityId");
            }
            activity = activityRepository.findById(request.getActivityId())
                    .orElseThrow(() -> new ResourceNotFoundException("Activity not found with id: " + request.getActivityId()));
            
            if (!activity.getAllowTimeSuggestions()) {
                throw new BusinessException("SUGGESTIONS_NOT_ALLOWED", "This activity does not allow time suggestions", "Choose a fixed slot");
            }
        } else {
            throw new BusinessException("INVALID_BOOKING", "Either availability slot or suggested time must be provided", "Provide slot or time");
        }

        // 3. Business Validation: Activity must be active
        if (!activity.getIsActive()) {
            throw new BusinessException("ACTIVITY_INACTIVE", "This activity is currently not available for booking", "Choose another activity");
        }

        // 4. Capacity checks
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

        // Check remaining capacity on the slot if applicable
        if (slot != null) {
            int alreadyBooked = bookingRepository
                    .findByAvailabilitySlotAvailabilitySlotIdAndBookingDateAndStatusNot(slot.getAvailabilitySlotId(), request.getDate(), BookingStatus.CANCELLED)
                    .stream()
                    .mapToInt(Booking::getParticipants)
                    .sum();
            int remaining = slot.getCapacity() - alreadyBooked;
            if (participants > remaining) {
                throw new BusinessException("NO_CAPACITY", "Not enough remaining spots in this slot", "Choose another slot or reduce participants");
            }
        } else {
            // If suggesting time, check global activity capacity for that date if applicable
            // For now, we'll just check if it exceeds activity.getMaxParticipants()
            if (activity.getMaxParticipants() != null && participants > activity.getMaxParticipants()) {
                throw new BusinessException("OVER_CAPACITY", "Participants exceed maximum allowed for this activity", "Reduce participants");
            }
        }

        // Pricing
        BigDecimal totalPrice;
        if (activity.getPricingType() == PricingType.PER_UNIT) {
            totalPrice = activity.getBasePrice().multiply(BigDecimal.valueOf(numberOfUnits));
        } else { // PER_PERSON
            totalPrice = activity.getBasePrice().multiply(BigDecimal.valueOf(participants));
        }

        // Financial Calculations
        BigDecimal depositRate = systemSettingService.getDepositRate();
        BigDecimal commissionRate = systemSettingService.getCommissionRate();

        BigDecimal depositAmount = totalPrice.multiply(depositRate);
        BigDecimal remainingAmount = totalPrice.subtract(depositAmount);
        BigDecimal commissionAmount = totalPrice.multiply(commissionRate);

        // Build booking
        Booking booking = Booking.builder()
                .bookingReference(generateReference(activity.getActivityId(), request.getDate()))
                .bookingDate(request.getDate())
                .participants(participants)
                .numberOfUnits(numberOfUnits)
                .totalPrice(totalPrice)
                .depositAmount(depositAmount)
                .remainingAmount(remainingAmount)
                .platformCommissionRate(commissionRate)
                .platformCommissionAmount(commissionAmount)
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .specialRequests(request.getSpecialRequests())
                .tourist(tourist)
                .activity(activity)
                .availabilitySlot(slot)
                .suggestedTime(request.getSuggestedTime())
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
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelBooking(String reference, Long userId) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with reference: " + reference));
        
        // Validation: Cannot cancel past bookings or already cancelled ones
        if (booking.getBookingDate().isBefore(LocalDate.now())) {
            throw new BusinessException("CANCEL_FORBIDDEN", "Cannot cancel a past booking", "Contact support for assistance");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("ALREADY_CANCELLED", "This booking is already cancelled", "");
        }

        // 24h Free Cancellation Logic
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime activityDateTime = LocalDateTime.of(booking.getBookingDate(), 
            booking.getAvailabilitySlot() != null ? booking.getAvailabilitySlot().getStartTime() : LocalTime.MIDNIGHT);
        
        if (now.plusHours(24).isBefore(activityDateTime)) {
            // Free cancellation (within 24h window)
            // In a real scenario, you'd trigger a Stripe Refund here
            booking.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            // Late cancellation -> non-refundable as per user instruction
            // Deposit stays in provider wallet (already processed on payment completion)
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void completeBooking(String reference, Long providerId) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking with reference " + reference + " not found"));

        if (booking.getActivity().getProvider().getUserId() != providerId) {
            throw new BusinessException("FORBIDDEN", "Only the activity provider can complete this booking", "");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "Booking cannot be completed from current status: " + booking.getStatus(), "");
        }

        booking.setStatus(com.example.djerbago.entities.enumirations.BookingStatus.COMPLETED);
        booking.setConfirmedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // Move funds from pending to available in wallet
        walletService.completeBookingPayment(booking);
    }

    private String generateReference(Long activityId, LocalDate date) {
        String datePart = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return String.format("DG-%s-%d-%s", datePart, activityId, randomPart);
    }

    private BookingResponseDto toResponseDto(Booking b) {
        return BookingResponseDto.builder()
                .bookingId(b.getBookingId())
                .bookingReference(b.getBookingReference())
                .activityId(b.getActivity().getActivityId())
                .activityTitle(b.getActivity().getTitle())
                .date(b.getBookingDate())
                .startTime(b.getAvailabilitySlot() != null ? b.getAvailabilitySlot().getStartTime() : null)
                .suggestedTime(b.getSuggestedTime())
                .participants(b.getParticipants())
                .numberOfUnits(b.getNumberOfUnits())
                .totalPrice(b.getTotalPrice())
                .status(b.getStatus())
                .paymentStatus(b.getPaymentStatus())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
