package com.example.djerbago.services;

import org.springframework.web.multipart.MultipartFile;
import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.users.Admin;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;

public interface AuthenticationService {
    Tourist signupTourist(SignUpTouristRequest request, MultipartFile image);
    Admin signupAdmin(SignUpAdminRequest request, MultipartFile image);
    Provider signupProvider(SignUpProviderRequest request, MultipartFile image);

    JwtAuthenticationResponse signin(SignInRequest request);

    void sendPhoneVerificationCode(String email);

    void confirmPhoneVerificationCode(String email, String code);

    void sendEmailVerificationCode(String email);

    void confirmEmailVerificationCode(String email, String code);
}
