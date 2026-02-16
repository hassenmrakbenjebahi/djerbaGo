package com.example.djerbago.DTOs.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long reviewId;
    private Long activityId;
    private String touristName;
    private Long touristId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
