package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.ReviewRequest;
import com.example.djerbago.DTOs.responses.ReviewResponse;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.Review;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.mapper.ReviewMapper;
import com.example.djerbago.repositories.ActivityRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.repositories.ReviewRepository;
import com.example.djerbago.repositories.TouristRepository;
import com.example.djerbago.services.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ActivityRepository activityRepository;
    private final TouristRepository touristRepository;
    private final ProviderRepository providerRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse createReview(ReviewRequest request, Long touristId) {
        Tourist tourist = touristRepository.findById(touristId)
                .orElseThrow(() -> new ResourceNotFoundException("Tourist not found"));

        Activity activity = activityRepository.findById(request.getActivityId())
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));

        // Optional: Check if tourist already reviewed this activity
        if (reviewRepository.existsByTouristUserIdAndActivityActivityId(touristId, activity.getActivityId())) {
            throw new IllegalStateException("You have already reviewed this activity");
        }

        Review review = Review.builder()
                .rating(request.getRating())
                .comment(request.getComment())
                .tourist(tourist)
                .activity(activity)
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update Activity rating
        updateActivityRating(activity);

        // Update Provider rating
        updateProviderRating(activity.getProvider());

        return reviewMapper.toDto(savedReview);
    }

    @Override
    public Page<ReviewResponse> getReviewsByActivity(Long activityId, Pageable pageable) {
        return reviewRepository.findByActivityActivityId(activityId, pageable)
                .map(reviewMapper::toDto);
    }

    @Override
    public Page<ReviewResponse> getReviewsByTourist(Long touristId, Pageable pageable) {
        return reviewRepository.findByTouristUserId(touristId, pageable)
                .map(reviewMapper::toDto);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, Long touristId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (review.getTourist().getUserId() != touristId) {
            throw new IllegalStateException("You can only delete your own reviews");
        }

        Activity activity = review.getActivity();
        Provider provider = activity.getProvider();

        reviewRepository.delete(review);

        // Update ratings
        updateActivityRating(activity);
        updateProviderRating(provider);
    }

    private void updateActivityRating(Activity activity) {
        Double avgRating = reviewRepository.getAverageRatingByActivityId(activity.getActivityId());
        activity.setRating(avgRating != null ? avgRating : 0.0);
        activityRepository.save(activity);
    }

    private void updateProviderRating(Provider provider) {
        // Average rating of all provider's activities
        Double avgRating = activityRepository.findByProviderUserId(provider.getUserId())
                .stream()
                .mapToDouble(Activity::getRating)
                .filter(r -> r > 0)
                .average()
                .orElse(0.0);
        
        provider.setRating(avgRating);
        // Also update total reviews for provider
        long totalReviews = activityRepository.findByProviderUserId(provider.getUserId())
                .stream()
                .mapToLong(a -> reviewRepository.countByActivityId(a.getActivityId()))
                .sum();
        
        provider.setTotalReviews((int) totalReviews);
        providerRepository.save(provider);
    }
}
