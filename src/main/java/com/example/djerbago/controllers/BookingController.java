package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.activity.BookingRequestDto;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.activity.BookingResponseDto;
import com.example.djerbago.SecurityUtil;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.TouristRepository;
import com.example.djerbago.services.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final TouristRepository touristRepository;

    @PostMapping
    @PreAuthorize("hasAuthority('TOURIST')")
    public ResponseEntity<ApiResponse<BookingResponseDto>> createBooking(
            @Valid @RequestBody BookingRequestDto request) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Tourist tourist = touristRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tourist", currentUserId));
        
        BookingResponseDto booking = bookingService.createBooking(request, tourist);
        return ResponseEntity.ok(ApiResponse.success(booking, "Booking created successfully"));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getBookingByReference(
            @PathVariable String reference) {
        BookingResponseDto booking = bookingService.getBookingByReference(reference);
        return ResponseEntity.ok(ApiResponse.success(booking, "Booking retrieved successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('TOURIST')")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getMyBookings() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        List<BookingResponseDto> bookings = bookingService.getTouristBookings(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(bookings, "Your bookings retrieved successfully"));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getProviderBookings() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        List<BookingResponseDto> bookings = bookingService.getProviderBookings(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(bookings, "Provider bookings retrieved successfully"));
    }

    @PostMapping("/{reference}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(@PathVariable String reference) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        bookingService.cancelBooking(reference, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully"));
    }

    @PostMapping("/{reference}/complete")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Void>> completeBooking(@PathVariable String reference) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        bookingService.completeBooking(reference, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Booking completed successfully"));
    }
}
