package com.example.djerbago.mapper;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.requests.activity.ProviderSummaryDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.enumirations.PricingType;
import com.example.djerbago.entities.users.Provider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActivityMapper {
    
    private final com.example.djerbago.repositories.ReviewRepository reviewRepository;
    /**
     * Convert CreateActivityDto to Activity entity
     */
    public Activity toEntity(CreateActivityDto dto, Provider provider) {
        if (dto == null) {
            return null;
        }

        return Activity.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .pricingType(dto.getPricingType() != null ? dto.getPricingType() : PricingType.PER_PERSON)
                .maxParticipantsPerUnit(dto.getMaxParticipantsPerUnit() != null ? dto.getMaxParticipantsPerUnit() : 1)
                .basePrice(dto.getBasePrice())
                .duration(dto.getDuration())
                .maxParticipants(dto.getMaxParticipants())
                .includedItems(dto.getIncludedItems())
                .requirements(dto.getRequirements())
                .allowTimeSuggestions(dto.getAllowTimeSuggestions() != null ? dto.getAllowTimeSuggestions() : false)
                .provider(provider)
                .isActive(true)
                .rating(0.0)
                .build();
    }

    /**
     * Convert Activity entity to ActivityDto
     */
    public ActivityDto toDto(Activity activity) {
        if (activity == null) {
            return null;
        }

        return ActivityDto.builder()
                .id(activity.getActivityId())
                .title(activity.getTitle())
                .description(activity.getDescription())
                .category(activity.getCategory())
                .pricingType(activity.getPricingType())
                .maxParticipantsPerUnit(activity.getMaxParticipantsPerUnit())
                .basePrice(activity.getBasePrice())
                .currency(activity.getCurrency())
                .duration(activity.getDuration())
                .maxParticipants(activity.getMaxParticipants())
                .images(activity.getImages())
                .includedItems(activity.getIncludedItems())
                .requirements(activity.getRequirements())
                .provider(toProviderSummary(activity.getProvider()))
                .isActive(activity.getIsActive())
                .allowTimeSuggestions(activity.getAllowTimeSuggestions())
                .rating(activity.getRating())
                .totalReviews(reviewRepository.countByActivityId(activity.getActivityId()).intValue())
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt())
                .build();
    }
    /**
     * Convert Provider to ProviderSummaryDto
     */
    private ProviderSummaryDto toProviderSummary(Provider provider) {
        if (provider == null) {
            return null;
        }

        return ProviderSummaryDto.builder()
                .id(provider.getUserId())
                .businessName(provider.getBusinessName())
                .isVerified(provider.isVerified())
                .build();
    }
}
