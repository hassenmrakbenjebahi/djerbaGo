package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.services.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activities")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    @PostMapping(consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<ActivityDto>> createActivity(@Valid @ModelAttribute CreateActivityDto dto) {
        ActivityDto activity = activityService.createActivity(dto);
        return ResponseEntity.ok(ApiResponse.success(activity, "Activity created successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Page<ActivityDto>>> getMyActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ActivityDto> activities = activityService.getMyActivities(page, size);
        return ResponseEntity.ok(ApiResponse.success(activities, "Your activities retrieved successfully"));
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<ActivityDto>> updateActivity(
            @PathVariable Long id,
            @Valid @ModelAttribute CreateActivityDto dto) {
        ActivityDto activity = activityService.updateActivity(id, dto);
        return ResponseEntity.ok(ApiResponse.success(activity, "Activity updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROVIDER')")
    public ResponseEntity<ApiResponse<Void>> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Activity deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ActivityDto>>> getAllActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ActivityDto> activities = activityService.getAllActiveActivities(page, size);
        return ResponseEntity.ok(ApiResponse.success(activities, "Activities retrieved successfully"));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<Page<ActivityDto>>> getActivitiesByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ActivityDto> activities = activityService.getActivitiesByCategory(category, page, size);
        return ResponseEntity.ok(ApiResponse.success(activities, "Activities in category " + category + " retrieved successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ActivityDto>>> searchActivities(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ActivityDto> activities = activityService.searchActivities(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success(activities, "Search results for " + keyword + " retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ActivityDto>> getActivityById(@PathVariable Long id) {
        ActivityDto activity = activityService.getActivityById(id);
        return ResponseEntity.ok(ApiResponse.success(activity, "Activity retrieved successfully"));
    }
}
