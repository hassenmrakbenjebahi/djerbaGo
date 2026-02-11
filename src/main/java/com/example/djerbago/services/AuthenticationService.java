package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.users.Admin;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;

public interface AuthenticationService {
    Tourist signupTourist(SignUpTouristRequest request);
    Admin signupAdmin(SignUpAdminRequest request);
    Provider signupProvider(SignUpProviderRequest request);

    JwtAuthenticationResponse signin(SignInRequest request);

    void sendPhoneVerificationCode(String email);

    void confirmPhoneVerificationCode(String email, String code);
}
