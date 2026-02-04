package com.example.djerbago.services.impl;

import com.example.djerbago.DTOs.requests.auth.RefreshTokenRequest;
import com.example.djerbago.DTOs.requests.auth.SignInRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpAdminRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpProviderRequest;
import com.example.djerbago.DTOs.requests.auth.SignUpTouristRequest;
import com.example.djerbago.DTOs.responses.JwtAuthenticationResponse;
import com.example.djerbago.entities.enumirations.USERROLE;
import com.example.djerbago.entities.users.Admin;
import com.example.djerbago.entities.users.Provider;
import com.example.djerbago.entities.users.RefreshToken;
import com.example.djerbago.entities.users.Tourist;
import com.example.djerbago.exceptions.EmailAlreadyExistsException;
import com.example.djerbago.repositories.AdminRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.repositories.RefreshTokenRepository;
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
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    @Override
    public JwtAuthenticationResponse signupTourist(SignUpTouristRequest request) {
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
        touristRepository.save(tourist);
        String jwt = jwtService.generateToken(tourist);
        RefreshToken refreshToken = createRefreshToken(tourist);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public JwtAuthenticationResponse signupAdmin(SignUpAdminRequest request) {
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
        adminRepository.save(admin);
        String jwt = jwtService.generateToken(admin);
        RefreshToken refreshToken = createRefreshToken(admin);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public JwtAuthenticationResponse signupProvider(SignUpProviderRequest request) {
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

        providerRepository.save(provider);
        String jwt = jwtService.generateToken(provider);
        RefreshToken refreshToken = createRefreshToken(provider);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public JwtAuthenticationResponse signin(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        String jwt = jwtService.generateToken(user);
        RefreshToken refreshToken = createRefreshToken(user);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) {
        return refreshTokenRepository.findByToken(request.getRefreshToken())
                .map(this::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtService.generateToken(user);
                    return JwtAuthenticationResponse.builder()
                            .token(token)
                            .refreshToken(request.getRefreshToken())
                            .build();
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

    public RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(SecurityConstants.REFRESH_TOKEN_EXPIRATION))
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
}
