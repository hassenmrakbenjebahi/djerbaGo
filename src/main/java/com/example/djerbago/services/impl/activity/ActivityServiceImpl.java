package com.example.djerbago.services.impl.activity;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.services.ActivityService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public class ActivityServiceImpl implements ActivityService {
    @Override
    public ActivityDto createActivity(CreateActivityDto dto) {
        return null;
    }

    @Override
    public Page<ActivityDto> getMyActivities(int page, int size) {
        return null;
    }

    @Override
    public ActivityDto updateActivity(Long id, CreateActivityDto dto) {
        return null;
    }

    @Override
    public void deleteActivity(Long id) {

    }
}
