package com.example.djerbago.DTOs.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private String field;
    private String message;
    private String code;
    private Object rejectedValue;
    private String resourceType;
    private Long resourceId;
    private String requiredRole;
    private String currentRole;
}
