package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.SignInRequest;
import com.example.djerbago.DTOs.requests.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.enumirations.USERROLE;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.repositories.UserRepository;
import com.example.djerbago.services.AuthenticationService;
import com.example.djerbago.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.djerbago.entities.users.User;


@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    @Override
    public JwtAuthenticationResponse signupTourist(SignUpTouristRequest request) {
        var tourist = Tourist.builder().firstName(request.getFirstName())
                .lastName(request.getLastName())
                .nationality(request.getNationality())
                .preferredLanguage(request.getPreferredLanguage())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber()).build();
        tourist.setRole(USERROLE.TOURIST);
        userRepository.save(tourist);
        var jwt = jwtService.generateToken(tourist);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }

    @Override
    public JwtAuthenticationResponse signin(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        var jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }
}
