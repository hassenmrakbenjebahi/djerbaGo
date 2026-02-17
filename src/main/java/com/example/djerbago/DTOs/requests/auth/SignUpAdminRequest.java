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
public class SignUpAdminRequest {
    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is mandatory")
    private String email;
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
    @NotBlank(message = "fullname is mandatory")
    private String fullName;
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone must be E.164 (e.g., +21655682727)")
    @NotBlank(message = "phone number is mandatory")
    private String phoneNumber;
    private String image;
}
