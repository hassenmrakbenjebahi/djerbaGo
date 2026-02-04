package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.enumirations.USERROLE;
import com.example.djerbago.entities.users.Admin;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.exceptions.EmailAlreadyExistsException;
import com.example.djerbago.repositories.AdminRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.repositories.TouristRepository;
import com.example.djerbago.repositories.UserRepository;
import com.example.djerbago.services.AuthenticationService;
import com.example.djerbago.services.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.djerbago.entities.users.User;
import com.example.djerbago.config.SecurityConstants;

import java.time.Instant;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final TouristRepository touristRepository;
    private final AdminRepository adminRepository;
    private  final ProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    @Override
    public Tourist signupTourist(SignUpTouristRequest request) {
        //  CHECK IF EMAIL ALREADY EXISTS
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // ✅ Throw exception - GlobalExceptionHandler will catch it!
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Tourist tourist = new Tourist(request.getFirstName(), request.getLastName(), request.getNationality(), request.getPreferredLanguage());
        tourist.setEmail(request.getEmail());
        tourist.setPassword(passwordEncoder.encode(request.getPassword()));
        tourist.setPhoneNumber(request.getPhoneNumber());
        tourist.setRole(USERROLE.TOURIST);
       return touristRepository.save(tourist);

    }

    @Override
    public Admin signupAdmin(SignUpAdminRequest request) {
        //  CHECK IF EMAIL ALREADY EXISTS
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // ✅ Throw exception - GlobalExceptionHandler will catch it!
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Admin admin = new Admin(request.getFullName());
        admin.setEmail(request.getEmail());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setPhoneNumber(request.getPhoneNumber());
        admin.setRole(USERROLE.ADMIN);
        return adminRepository.save(admin);

    }

    @Override
    public Provider signupProvider(SignUpProviderRequest request) {
        //  CHECK IF EMAIL ALREADY EXISTS
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // ✅ Throw exception - GlobalExceptionHandler will catch it!
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Provider provider = new Provider();
        provider.setLicenseNumber(request.getLicenseNumber());
        provider.setEmail(request.getEmail());
        provider.setPassword(passwordEncoder.encode(request.getPassword()));
        provider.setPhoneNumber(request.getPhoneNumber());
        provider.setRole(USERROLE.PROVIDER);
        provider.setBusinessName(request.getBusinessName());
        provider.setAdress(request.getAdress());

        return providerRepository.save(provider);

    }

    @Override
    public JwtAuthenticationResponse signin(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        String jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .build();
    }

}
