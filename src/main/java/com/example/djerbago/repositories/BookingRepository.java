package com.example.djerbago.repositories;

import com.example.djerbago.entities.Booking;
import com.example.djerbago.entities.enumirations.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByTouristUserId(Long touristId);
    List<Booking> findByActivityProviderUserId(Long providerId);
    List<Booking> findByAvailabilitySlotAvailabilitySlotIdAndBookingDateAndStatusNot(Long availabilitySlotId, LocalDate bookingDate, BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    long countByStatus(@Param("status") BookingStatus status);

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.paymentStatus = 'PAID' OR b.paymentStatus = 'PARTIALLY_PAID'")
    BigDecimal sumTotalRevenue();

    @Query("SELECT SUM(b.platformCommissionAmount) FROM Booking b WHERE b.paymentStatus = 'PAID' OR b.paymentStatus = 'PARTIALLY_PAID'")
    BigDecimal sumTotalCommission();

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdAt, '%Y-%m') as month, SUM(b.platformCommissionAmount) as total " +
           "FROM Booking b WHERE b.paymentStatus = 'PAID' OR b.paymentStatus = 'PARTIALLY_PAID' " +
           "GROUP BY FUNCTION('DATE_FORMAT', b.createdAt, '%Y-%m')")
    List<Object[]> getCommissionByMonth();
}
