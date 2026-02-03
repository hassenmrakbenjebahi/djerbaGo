package com.example.djerbago.DTOs.requests.activity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderSummaryDto {
    private Long id;
    private String businessName;
    private Boolean isVerified;
}
