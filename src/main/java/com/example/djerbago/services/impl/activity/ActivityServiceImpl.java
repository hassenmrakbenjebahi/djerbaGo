package com.example.djerbago.services.impl.activity;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.SecurityUtil;
import com.example.djerbago.exceptions.ForbiddenException;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.repositories.ActivityRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.services.ActivityService;
import com.example.djerbago.services.FileUploadService;
import com.example.djerbago.entities.enumirations.ActivityCategory;
import lombok.RequiredArgsConstructor;
import com.example.djerbago.mapper.ActivityMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
    private final ActivityRepository activityRepository;
    private final ProviderRepository providerRepository;
    private final ActivityMapper activityMapper;
    private final FileUploadService fileUploadService;

    @Override
    @Transactional
    public ActivityDto createActivity(CreateActivityDto dto) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Provider provider = providerRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", currentUserId));

        Activity activity = activityMapper.toEntity(dto, provider);
        
        List<String> imagePaths = fileUploadService.uploadFiles(dto.getImageFiles());
        activity.setImages(imagePaths);

        Activity savedActivity = activityRepository.save(activity);
        return activityMapper.toDto(savedActivity);
    }

    @Override
    public Page<ActivityDto> getMyActivities(int page, int size) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        Page<Activity> activities = activityRepository.findByProviderUserId(currentUserId, pageable);
        return activities.map(activityMapper::toDto);
    }

    @Override
    @Transactional
    public ActivityDto updateActivity(Long id, CreateActivityDto dto) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity", id));

        if (activity.getProvider().getUserId() != currentUserId) {
            throw new ForbiddenException("You do not have permission to update this activity", "OWNER", "OTHER_PROVIDER");
        }

        activity.setTitle(dto.getTitle());
        activity.setDescription(dto.getDescription());
        activity.setCategory(dto.getCategory());
        activity.setBasePrice(dto.getBasePrice());
        activity.setDuration(dto.getDuration());
        activity.setMaxParticipants(dto.getMaxParticipants());
        
        if (dto.getImageFiles() != null && !dto.getImageFiles().isEmpty()) {
            List<String> imagePaths = fileUploadService.uploadFiles(dto.getImageFiles());
            activity.setImages(imagePaths);
        }
        
        activity.setIncludedItems(dto.getIncludedItems());
        activity.setRequirements(dto.getRequirements());
        activity.setAllowTimeSuggestions(dto.getAllowTimeSuggestions() != null ? dto.getAllowTimeSuggestions() : false);

        Activity updatedActivity = activityRepository.save(activity);
        return activityMapper.toDto(updatedActivity);
    }

    @Override
    @Transactional
    public void deleteActivity(Long id) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity", id));

        if (activity.getProvider().getUserId() != currentUserId) {
            throw new ForbiddenException("You do not have permission to delete this activity", "OWNER", "OTHER_PROVIDER");
        }

        activityRepository.delete(activity);
    }

    @Override
    public Page<ActivityDto> getAllActiveActivities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return activityRepository.findByIsActiveTrue(pageable).map(activityMapper::toDto);
    }

    @Override
    public Page<ActivityDto> getActivitiesByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        ActivityCategory activityCategory = ActivityCategory.valueOf(category.toUpperCase());
        return activityRepository.findByCategoryAndIsActiveTrue(activityCategory, pageable).map(activityMapper::toDto);
    }

    @Override
    public Page<ActivityDto> searchActivities(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return activityRepository.search(keyword, pageable).map(activityMapper::toDto);
    }

    @Override
    public ActivityDto getActivityById(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity", id));
        return activityMapper.toDto(activity);
    }
}
