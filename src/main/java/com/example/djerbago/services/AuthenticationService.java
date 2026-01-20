package com.example.djerbago.services;

import com.example.djerbago.DTOs.requests.SignInRequest;
import com.example.djerbago.DTOs.requests.SignUpRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signup(SignUpRequest request);

    JwtAuthenticationResponse signin(SignInRequest request);
}
