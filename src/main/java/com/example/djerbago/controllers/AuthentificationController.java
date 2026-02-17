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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequestMapping("/auth")
@RestController
@RequiredArgsConstructor
public class AuthentificationController {
    private final AuthenticationService authenticationService;

    @PostMapping(value = "/sign-up/tourist", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Tourist>> signupTourist(
            @RequestPart("tourist") @Valid SignUpTouristRequest tourist,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Tourist response = authenticationService.signupTourist(tourist, image);
        return ResponseEntity.ok(ApiResponse.success(response, "tourist added successfully"));
    }

    @PostMapping(value = "/sign-up/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Admin>> signupAdmin(
            @RequestPart("admin") @Valid SignUpAdminRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Admin response = authenticationService.signupAdmin(request, image);
        return ResponseEntity.ok(ApiResponse.success(response, "admin added successfully"));
    }

    @PostMapping(value = "/sign-up/provider", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Provider>> signupProvider(
            @RequestPart("provider") @Valid SignUpProviderRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Provider response = authenticationService.signupProvider(request, image);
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

    @PostMapping("/verify/email/send")
    public ResponseEntity<ApiResponse<String>> sendEmailCode(@Valid @RequestBody SendPhoneCodeRequest request) {
        authenticationService.sendEmailVerificationCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("OK", "Email verification code sent"));
    }

    @PostMapping("/verify/email/confirm")
    public ResponseEntity<ApiResponse<String>> confirmEmailCode(@Valid @RequestBody ConfirmPhoneCodeRequest request) {
        authenticationService.confirmEmailVerificationCode(request.getEmail(), request.getCode());
        return ResponseEntity.ok(ApiResponse.success("OK", "Email verified successfully"));
    }
}