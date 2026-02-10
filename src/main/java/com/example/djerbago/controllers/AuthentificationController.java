package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.requests.auth.SendPhoneCodeRequest;
import com.example.djerbago.DTOs.requests.auth.ConfirmPhoneCodeRequest;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.users.Admin;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;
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
    public ResponseEntity<ApiResponse<Tourist>> signupTourist(@Valid @RequestBody SignUpTouristRequest tourist) {
        Tourist response = authenticationService.signupTourist(tourist);
        return ResponseEntity.ok(ApiResponse.success(response, "tourist added successfully"));
    }
    @PostMapping("/sign-up/admin")
    public ResponseEntity<ApiResponse<Admin>> signupAdmin(@Valid@RequestBody SignUpAdminRequest request) {
        Admin response = authenticationService.signupAdmin(request);
        return ResponseEntity.ok(ApiResponse.success(response, "admin added successfully"));
    }
    @PostMapping("/sign-up/provider")
    public ResponseEntity<ApiResponse<Provider>> signupProvider(@Valid @RequestBody SignUpProviderRequest request) {
        Provider response = authenticationService.signupProvider(request);
        return ResponseEntity.ok(ApiResponse.success(response, "provider added successfully"));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signin(@Valid @RequestBody SignInRequest request) {
        JwtAuthenticationResponse response = authenticationService.signin(request);
        return ResponseEntity.ok(ApiResponse.success(response, "sign in successful"));
    }

    @PostMapping("/verify/phone/send")
    public ResponseEntity<ApiResponse<String>> sendPhoneCode(@Valid @RequestBody SendPhoneCodeRequest request) {
        authenticationService.sendPhoneVerificationCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("OK", "Verification code sent"));
    }

    @PostMapping("/verify/phone/confirm")
    public ResponseEntity<ApiResponse<String>> confirmPhoneCode(@Valid @RequestBody ConfirmPhoneCodeRequest request) {
        authenticationService.confirmPhoneVerificationCode(request.getEmail(), request.getCode());
        return ResponseEntity.ok(ApiResponse.success("OK", "Phone verified successfully"));
    }
}