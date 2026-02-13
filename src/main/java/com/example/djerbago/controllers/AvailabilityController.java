package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.activity.CreateAvailabilitySlotDto;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.activity.AvailabilitySlotDto;
import com.example.djerbago.services.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping("/activities/{activityId}/slots")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Void>> addSlotsToActivity(
            @PathVariable Long activityId,
            @Valid @RequestBody List<CreateAvailabilitySlotDto> slots) {
        availabilityService.addSlotsToActivity(activityId, slots);
        return ResponseEntity.ok(ApiResponse.success("Slots added successfully to activity"));
    }

    @GetMapping("/activities/{activityId}/slots")
    public ResponseEntity<ApiResponse<List<AvailabilitySlotDto>>> getAvailableSlotsForActivity(
            @PathVariable Long activityId) {
        List<AvailabilitySlotDto> slots = availabilityService.getAvailableSlotsForActivity(activityId);
        return ResponseEntity.ok(ApiResponse.success(slots, "Available slots retrieved successfully"));
    }

    @GetMapping("/slots/{slotId}/remaining")
    public ResponseEntity<ApiResponse<Integer>> getRemainingSpots(
            @PathVariable Long slotId,
            @RequestParam LocalDate date) {
        int remaining = availabilityService.calculateRemainingSpots(slotId, date);
        return ResponseEntity.ok(ApiResponse.success(remaining, "Remaining spots calculated successfully"));
    }
}
