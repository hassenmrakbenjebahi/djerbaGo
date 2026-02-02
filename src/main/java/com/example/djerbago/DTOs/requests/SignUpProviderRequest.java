package com.example.djerbago.DTOs.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpProviderRequest {
    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is mandatory")
    private String email;
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
    @NotBlank(message = "business name is mandatory")
    private String businessName;
    @NotBlank(message = "license number is mandatory")
    private String licenseNumber;
    @NotBlank(message = "adress is mandatory")
    private String adress;
    @Pattern(regexp = "\\d{8}", message = "Phone must be 8 digits")
    private String phoneNumber;
    //  Geocoordination , coordinates
    private Double latitude;
    private Double longitude;
}
