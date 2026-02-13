package com.example.djerbago.repositories;

import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.enumirations.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByTouristUserId(Long touristId);
    List<Booking> findByActivityProviderUserId(Long providerId);
    List<Booking> findByAvailabilitySlotAvailabilitySlotIdAndBookingDateAndStatusNot(Long availabilitySlotId, LocalDate bookingDate, BookingStatus status);
}
