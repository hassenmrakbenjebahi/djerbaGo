package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.ReviewRequest;
import com.example.djerbago.DTOs.responses.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    ReviewResponse createReview(ReviewRequest request, Long touristId);
    Page<ReviewResponse> getReviewsByActivity(Long activityId, Pageable pageable);
    Page<ReviewResponse> getReviewsByTourist(Long touristId, Pageable pageable);
    void deleteReview(Long reviewId, Long touristId);
}
