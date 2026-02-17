package com.example.djerbago.DTOs.requests.auth;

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
public class SignUpTouristRequest {
    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is mandatory")
    private String email;
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
    @NotBlank(message = "first name is mandatory")
    private String firstName;
    @NotBlank(message = "last name is mandatory")
    private String lastName;
    @NotBlank(message = "nationality is mandatory")
    private String nationality;
    @NotBlank(message = "preferred language is mandatory")
    private String preferredLanguage;
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone must be E.164 (e.g., +21655682727)")
    private String phoneNumber;
    private String image;
}
