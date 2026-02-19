package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.activity.BookingRequestDto;
import com.example.djerbago.DTOs.responses.activity.BookingResponseDto;
import com.example.djerbago.entities.users.Tourist;

import java.util.List;

public interface BookingService {
    BookingResponseDto createBooking(BookingRequestDto request, Tourist tourist);
    BookingResponseDto getBookingByReference(String reference);
    List<BookingResponseDto> getTouristBookings(Long touristId);
    List<BookingResponseDto> getProviderBookings(Long providerId);
    List<BookingResponseDto> getAllBookings();
    void cancelBooking(String reference, Long userId);
    void completeBooking(String reference, Long providerId);
}
