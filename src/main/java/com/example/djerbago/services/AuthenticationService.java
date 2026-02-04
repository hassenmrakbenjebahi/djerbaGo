package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signupTourist(SignUpTouristRequest request);
    JwtAuthenticationResponse signupAdmin(SignUpAdminRequest request);
    JwtAuthenticationResponse signupProvider(SignUpProviderRequest request);

    JwtAuthenticationResponse signin(SignInRequest request);
    JwtAuthenticationResponse refreshToken(com.example.djerbago.DTOs.requests.auth.RefreshTokenRequest request);
}
