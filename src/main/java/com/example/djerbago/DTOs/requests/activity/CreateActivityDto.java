package com.example.djerbago.DTOs.requests.activity;

import com.example.djerbago.entities.enumirations.ActivityCategory;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class CreateActivityDto {
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 20, max = 5000, message = "Description must be between 20 and 5000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private ActivityCategory category;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "10000.00", message = "Price must not exceed 10,000")
    private Double basePrice;

    @NotNull(message = "Duration is required")
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 1440, message = "Duration cannot exceed 24 hours")
    private Integer duration;

    @NotNull(message = "Maximum participants is required")
    @Min(value = 1, message = "Must allow at least 1 participant")
    @Max(value = 100, message = "Maximum participants cannot exceed 100")
    private Integer maxParticipants;

    @Size(max = 10, message = "Maximum 10 images allowed")
    private List<MultipartFile> imageFiles;

    private List<String> includedItems;

    private List<String> requirements;
}
