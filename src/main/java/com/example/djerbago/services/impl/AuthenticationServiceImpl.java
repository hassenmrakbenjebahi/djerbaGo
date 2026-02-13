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
import com.example.djerbago.exceptions.UnauthorizedException;
import com.example.djerbago.repositories.AdminRepository;
import com.example.djerbago.repositories.ProviderRepository;
import com.example.djerbago.repositories.TouristRepository;
import com.example.djerbago.repositories.UserRepository;
import com.example.djerbago.services.AuthenticationService;
import com.example.djerbago.services.JwtService;
import com.example.djerbago.services.SmsService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.djerbago.entities.users.User;

import java.security.SecureRandom;
import java.time.LocalDateTime;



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
    private final SmsService smsService;

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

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
       Tourist saved = touristRepository.save(tourist);
        initiatePhoneVerification(saved);
        return saved;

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
        Admin saved = adminRepository.save(admin);
        initiatePhoneVerification(saved);
        return saved;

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

        Provider saved = providerRepository.save(provider);
        initiatePhoneVerification(saved);
        return saved;

    }

    @Override
    public JwtAuthenticationResponse signin(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.isPhoneVerified()) {
            throw new UnauthorizedException("Phone number not verified. Please verify to sign in.");
        }
        String jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .build();
    }

    @Override
    public void sendPhoneVerificationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isPhoneVerified()) {
            return; // already verified; silently ignore or throw if preferred
        }
        // throttle resend
        if (user.getLastOtpSentAt() != null && user.getLastOtpSentAt().isAfter(LocalDateTime.now().minusSeconds(RESEND_COOLDOWN_SECONDS))) {
            throw new IllegalStateException("Please wait before requesting another code.");
        }
        // generate and store new code
        String code = generateOtp(OTP_LENGTH);
        user.setPhoneVerificationHash(passwordEncoder.encode(code));
        user.setPhoneVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        user.setLastOtpSentAt(LocalDateTime.now());
        userRepository.save(user);
        // send SMS
        String message = "Your DjerbaGo verification code is: " + code + ". It expires in 10 minutes.";
        smsService.sendSms(user.getPhoneNumber(), message);
    }

    @Override
    public void confirmPhoneVerificationCode(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isPhoneVerified()) {
            return; // already verified
        }
        if (user.getPhoneVerificationExpiry() == null || LocalDateTime.now().isAfter(user.getPhoneVerificationExpiry())) {
            throw new IllegalStateException("Verification code expired. Please request a new one.");
        }
        if (user.getPhoneVerificationHash() == null || !passwordEncoder.matches(code, user.getPhoneVerificationHash())) {
            throw new IllegalArgumentException("Invalid verification code.");
        }
        // success
        user.setPhoneVerified(true);
        user.setPhoneVerificationHash(null);
        user.setPhoneVerificationExpiry(null);
        userRepository.save(user);
    }

    private void initiatePhoneVerification(User user) {
        // on sign-up, send code immediately
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) {
            return;
        }
        String code = generateOtp(OTP_LENGTH);
        user.setPhoneVerified(false);
        user.setPhoneVerificationHash(passwordEncoder.encode(code));
        user.setPhoneVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        user.setLastOtpSentAt(LocalDateTime.now());
        userRepository.save(user);
        String message = "Welcome to DjerbaGo! Your verification code is: " + code + ". It expires in 10 minutes.";
        smsService.sendSms(user.getPhoneNumber(), message);
    }

    private String generateOtp(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

}
