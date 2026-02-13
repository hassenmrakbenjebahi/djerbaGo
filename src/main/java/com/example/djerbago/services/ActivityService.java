package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import org.springframework.data.domain.Page;

public interface ActivityService {
    ActivityDto createActivity(CreateActivityDto dto);
    Page<ActivityDto> getMyActivities(int page, int size);
    ActivityDto updateActivity(Long id, CreateActivityDto dto);
    void deleteActivity(Long id);
    Page<ActivityDto> getAllActiveActivities(int page, int size);
    Page<ActivityDto> getActivitiesByCategory(String category, int page, int size);
    Page<ActivityDto> searchActivities(String keyword, int page, int size);
    ActivityDto getActivityById(Long id);
}
