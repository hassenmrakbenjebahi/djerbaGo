package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.ReviewRequest;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.ReviewResponse;
import com.example.djerbago.SecurityUtil;
import com.example.djerbago.services.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasAuthority('TOURIST')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @Valid @RequestBody ReviewRequest request) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        ReviewResponse review = reviewService.createReview(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success(review, "Review submitted successfully"));
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getActivityReviews(
            @PathVariable Long activityId,
            Pageable pageable) {
        Page<ReviewResponse> reviews = reviewService.getReviewsByActivity(activityId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reviews, "Activity reviews retrieved successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('TOURIST')")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getMyReviews(Pageable pageable) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Page<ReviewResponse> reviews = reviewService.getReviewsByTourist(currentUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reviews, "Your reviews retrieved successfully"));
    }

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasAuthority('TOURIST')")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        reviewService.deleteReview(reviewId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully"));
    }
}
