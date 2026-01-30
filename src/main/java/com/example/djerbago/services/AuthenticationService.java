package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.SignInRequest;
import com.example.djerbago.DTOs.requests.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signupTourist(SignUpTouristRequest request);

    JwtAuthenticationResponse signin(SignInRequest request);
}
