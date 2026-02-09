package com.example.djerbago.services.impl.activity;

import com.example.djerbago.DTOs.requests.activity.CreateActivityDto;
import com.example.djerbago.DTOs.responses.activity.ActivityDto;
import com.example.djerbago.config.UserPrincipal;
import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.exceptions.ResourceNotFoundException;
import com.example.djerbago.mapper.ActivityMapper;
import com.example.djerbago.repositories.ActivityRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.services.FileUploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityServiceImplTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private FileUploadService fileUploadService;

    @InjectMocks
    private ActivityServiceImpl activityService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void createActivity_Success() {
        // Arrange
        CreateActivityDto dto = new CreateActivityDto();
        dto.setTitle("Test Activity");
        dto.setImageFiles(new ArrayList<>());

        Provider provider = new Provider();
        provider.setUserId(TEST_USER_ID);

        Activity activity = new Activity();
        Activity savedActivity = new Activity();
        ActivityDto expectedDto = ActivityDto.builder().id(1L).title("Test Activity").build();

        UserPrincipal principal = new UserPrincipal(TEST_USER_ID, "test@example.com", "password", new ArrayList<>());

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(providerRepository.findById(TEST_USER_ID)).thenReturn(Optional.of(provider));
        when(activityMapper.toEntity(any(), any())).thenReturn(activity);
        when(fileUploadService.uploadFiles(any())).thenReturn(new ArrayList<>());
        when(activityRepository.save(any())).thenReturn(savedActivity);
        when(activityMapper.toDto(any())).thenReturn(expectedDto);

        // Act
        ActivityDto result = activityService.createActivity(dto);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDto.getTitle(), result.getTitle());
        verify(activityRepository).save(activity);
        verify(fileUploadService).uploadFiles(dto.getImageFiles());
    }

    @Test
    void createActivity_ProviderNotFound_ThrowsException() {
        // Arrange
        CreateActivityDto dto = new CreateActivityDto();
        UserPrincipal principal = new UserPrincipal(TEST_USER_ID, "test@example.com", "password", new ArrayList<>());

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(providerRepository.findById(TEST_USER_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> activityService.createActivity(dto));
        verify(activityRepository, never()).save(any());
    }
}
