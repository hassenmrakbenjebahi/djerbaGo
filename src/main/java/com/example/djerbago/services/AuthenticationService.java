package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.SignInRequest;
import com.example.djerbago.DTOs.requests.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signupTourist(SignUpTouristRequest request);
    JwtAuthenticationResponse signupAdmin(SignUpAdminRequest request);
    JwtAuthenticationResponse signupProvider(SignUpProviderRequest request);

    JwtAuthenticationResponse signin(SignInRequest request);
}
