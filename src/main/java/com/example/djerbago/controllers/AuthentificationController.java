package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.auth.RefreshTokenRequest;
import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.services.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/auth")
@RestController
@RequiredArgsConstructor
public class AuthentificationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/sign-up/tourist")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signupTourist(@Valid @RequestBody SignUpTouristRequest tourist) {
        JwtAuthenticationResponse response = authenticationService.signupTourist(tourist);
        return ResponseEntity.ok(ApiResponse.success(response, "tourist added successfully"));
    }
    @PostMapping("/sign-up/admin")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signupAdmin(@Valid@RequestBody SignUpAdminRequest request) {
        JwtAuthenticationResponse response = authenticationService.signupAdmin(request);
        return ResponseEntity.ok(ApiResponse.success(response, "admin added successfully"));
    }
    @PostMapping("/sign-up/provider")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signupProvider(@Valid @RequestBody SignUpProviderRequest request) {
        JwtAuthenticationResponse response = authenticationService.signupProvider(request);
        return ResponseEntity.ok(ApiResponse.success(response, "provider added successfully"));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signin(@Valid @RequestBody SignInRequest request) {
        JwtAuthenticationResponse response = authenticationService.signin(request);
        return ResponseEntity.ok(ApiResponse.success(response, "sign in successful"));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        JwtAuthenticationResponse response = authenticationService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response, "token refreshed successfully"));
    }
}