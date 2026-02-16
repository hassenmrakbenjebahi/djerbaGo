package com.example.djerbago.mapper;

import com.example.djerbago.DTOs.responses.ReviewResponse;
import com.example.djerbago.entities.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toDto(Review review) {
        if (review == null) {
            return null;
        }

        return ReviewResponse.builder()
                .reviewId(review.getReviewId())
                .activityId(review.getActivity().getActivityId())
                .touristId(review.getTourist().getUserId())
                .touristName(review.getTourist().getFirstName() + " " + review.getTourist().getLastName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
