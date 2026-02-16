package com.example.djerbago.DTOs.responses.activity;

import com.example.djerbago.DTOs.requests.activity.ProviderSummaryDto;
import com.example.djerbago.entities.enumirations.ActivityCategory;
import com.example.djerbago.entities.enumirations.PricingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityDto {
    private Long id;
    private String title;
    private String description;
    private ActivityCategory category;
    private PricingType pricingType;
    private Integer maxParticipantsPerUnit;
    private BigDecimal basePrice;
    private String currency;
    private Integer duration;
    private Integer maxParticipants;
    private List<String> images;
    private List<String> includedItems;
    private List<String> requirements;
    private ProviderSummaryDto provider;
    private Boolean isActive;
    private Boolean allowTimeSuggestions;
    private Double rating;
    private Integer totalReviews;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
