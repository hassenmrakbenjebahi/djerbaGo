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
import com.example.djerbago.services.EmailService;
import com.example.djerbago.services.FileUploadService;
import com.example.djerbago.services.JwtService;
import com.example.djerbago.services.SmsService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.djerbago.entities.users.User;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;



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
    private final EmailService emailService;
    private final FileUploadService fileUploadService;

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

    @Override
    public Tourist signupTourist(SignUpTouristRequest request, MultipartFile image) {
        //  CHECK IF EMAIL ALREADY EXISTS
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // ✅ Throw exception - GlobalExceptionHandler will catch it!
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Tourist tourist = new Tourist(request.getFirstName(), request.getLastName(), request.getNationality(), request.getPreferredLanguage());
        tourist.setEmail(request.getEmail());
        tourist.setPassword(passwordEncoder.encode(request.getPassword()));
        tourist.setPhoneNumber(request.getPhoneNumber());

        if (image != null && !image.isEmpty()) {
            tourist.setImage(fileUploadService.uploadFile(image));
        } else {
            tourist.setImage(request.getImage());
        }

        tourist.setRole(USERROLE.TOURIST);
       Tourist saved = touristRepository.save(tourist);
        initiatePhoneVerification(saved);
        return saved;

    }

    @Override
    public Admin signupAdmin(SignUpAdminRequest request, MultipartFile image) {
        //  CHECK IF EMAIL ALREADY EXISTS
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // ✅ Throw exception - GlobalExceptionHandler will catch it!
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Admin admin = new Admin(request.getFullName());
        admin.setEmail(request.getEmail());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setPhoneNumber(request.getPhoneNumber());

        if (image != null && !image.isEmpty()) {
            admin.setImage(fileUploadService.uploadFile(image));
        } else {
            admin.setImage(request.getImage());
        }

        admin.setRole(USERROLE.ADMIN);
        Admin saved = adminRepository.save(admin);
        initiateEmailVerification(saved);
        return saved;

    }

    @Override
    public Provider signupProvider(SignUpProviderRequest request, MultipartFile image) {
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

        if (image != null && !image.isEmpty()) {
            provider.setImage(fileUploadService.uploadFile(image));
        } else {
            provider.setImage(request.getImage());
        }

        provider.setRole(USERROLE.PROVIDER);
        provider.setBusinessName(request.getBusinessName());
        provider.setAdress(request.getAdress());

        Provider saved = providerRepository.save(provider);
        initiateEmailVerification(saved);
        return saved;

    }

    @Override
    public JwtAuthenticationResponse signin(SignInRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (DisabledException e) {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

            if (user.getRole() == USERROLE.TOURIST) {
                throw new UnauthorizedException("Phone number not verified. Please verify to sign in.");
            } else {
                throw new UnauthorizedException("Email not verified. Please verify your email to sign in.");
            }
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        String jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .build();
    }

    @Override
    public void sendPhoneVerificationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isVerified()) {
            return; // already verified; silently ignore or throw if preferred
        }
        // throttle resend
        if (user.getLastOtpSentAt() != null && user.getLastOtpSentAt().isAfter(LocalDateTime.now().minusSeconds(RESEND_COOLDOWN_SECONDS))) {
            throw new IllegalStateException("Please wait before requesting another code.");
        }
        // generate and store new code
        String code = generateOtp(OTP_LENGTH);
        user.setVerificationHash(passwordEncoder.encode(code));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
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
        if (user.isVerified()) {
            return; // already verified
        }
        if (user.getVerificationExpiry() == null || LocalDateTime.now().isAfter(user.getVerificationExpiry())) {
            throw new IllegalStateException("Verification code expired. Please request a new one.");
        }
        if (user.getVerificationHash() == null || !passwordEncoder.matches(code, user.getVerificationHash())) {
            throw new IllegalArgumentException("Invalid verification code.");
        }
        // success
        user.setVerified(true);
        user.setVerificationHash(null);
        user.setVerificationExpiry(null);
        userRepository.save(user);
    }

    @Override
    public void sendEmailVerificationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isVerified()) {
            return;
        }
        if (user.getLastOtpSentAt() != null && user.getLastOtpSentAt().isAfter(LocalDateTime.now().minusSeconds(RESEND_COOLDOWN_SECONDS))) {
            throw new IllegalStateException("Please wait before requesting another code.");
        }
        String code = generateOtp(OTP_LENGTH);
        user.setVerificationHash(passwordEncoder.encode(code));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        user.setLastOtpSentAt(LocalDateTime.now());
        userRepository.save(user);

        String subject = "DjerbaGo - Email Verification";
        emailService.sendHtmlEmail(user.getEmail(), subject, "email-verification", Map.of("otp", code));
    }

    @Override
    public void confirmEmailVerificationCode(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isVerified()) {
            return;
        }
        if (user.getVerificationExpiry() == null || LocalDateTime.now().isAfter(user.getVerificationExpiry())) {
            throw new IllegalStateException("Verification code expired. Please request a new one.");
        }
        if (user.getVerificationHash() == null || !passwordEncoder.matches(code, user.getVerificationHash())) {
            throw new IllegalArgumentException("Invalid verification code.");
        }
        user.setVerified(true);
        user.setVerificationHash(null);
        user.setVerificationExpiry(null);
        userRepository.save(user);
    }

    private void initiatePhoneVerification(User user) {
        // on sign-up, send code immediately
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) {
            return;
        }
        String code = generateOtp(OTP_LENGTH);
        user.setVerified(false);
        user.setVerificationHash(passwordEncoder.encode(code));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        user.setLastOtpSentAt(LocalDateTime.now());
        userRepository.save(user);
        String message = "Welcome to DjerbaGo! Your verification code is: " + code + ". It expires in 10 minutes.";
        smsService.sendSms(user.getPhoneNumber(), message);
    }

    private void initiateEmailVerification(User user) {
        String code = generateOtp(OTP_LENGTH);
        user.setVerified(false);
        user.setVerificationHash(passwordEncoder.encode(code));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        user.setLastOtpSentAt(LocalDateTime.now());
        userRepository.save(user);

        String subject = "Welcome to DjerbaGo! Verify your email";
        emailService.sendHtmlEmail(user.getEmail(), subject, "email-verification", Map.of("otp", code));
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
