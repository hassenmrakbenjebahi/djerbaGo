package com.example.djerbago.controllers;

import com.example.djerbago.DTOs.requests.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.ApiResponse;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.services.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/auth")
@RestController
@RequiredArgsConstructor
public class AuthentificationController {
private final AuthenticationService authenticationService;
@PostMapping("/sign-up/tourist")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> signupTourist(@RequestBody SignUpTouristRequest tourist) {
    JwtAuthenticationResponse response = authenticationService.signupTourist(tourist);
    return ResponseEntity.ok(ApiResponse.success(response,"tourist added successfully"));
}
}
