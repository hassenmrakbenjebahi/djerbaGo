package com.example.djerbago.DTOs.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpTouristRequest {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String nationality;
    private String preferredLanguage;
    private String phoneNumber;
}
