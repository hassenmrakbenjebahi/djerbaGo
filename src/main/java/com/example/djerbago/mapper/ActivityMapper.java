package com.example.djerbago.mapper;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.requests.activity.ProviderSummaryDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.users.Provider;
import org.springframework.stereotype.Component;

@Component
public class ActivityMapper {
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
                .basePrice(dto.getBasePrice())
                .duration(dto.getDuration())
                .maxParticipants(dto.getMaxParticipants())
                .images(dto.getImages())
                .includedItems(dto.getIncludedItems())
                .requirements(dto.getRequirements())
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
                .basePrice(activity.getBasePrice())
                .currency(activity.getCurrency())
                .duration(activity.getDuration())
                .maxParticipants(activity.getMaxParticipants())
                .images(activity.getImages())
                .includedItems(activity.getIncludedItems())
                .requirements(activity.getRequirements())
                .provider(toProviderSummary(activity.getProvider()))
                .isActive(activity.getIsActive())
                .rating(activity.getRating())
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
