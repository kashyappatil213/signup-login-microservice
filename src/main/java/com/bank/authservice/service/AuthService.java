package com.bank.authservice.service;

import com.bank.authservice.dto.AuthResponse;
import com.bank.authservice.dto.RegisterRequest;
import com.bank.authservice.entity.User;
import com.bank.authservice.enums.OtpPurpose;
import com.bank.authservice.enums.RoleType;
import com.bank.authservice.exception.ResourceNotFoundException;
import com.bank.authservice.exception.UserAlreadyExistsException;
import com.bank.authservice.repository.UserRepository;
import com.bank.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final JwtService jwtService;

    public String register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        if (userRepository.existsByCustomerId(request.getCustomerId())) {
            throw new UserAlreadyExistsException("Customer ID already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .customerId(request.getCustomerId())
                .role(RoleType.CUSTOMER)
                .emailVerified(false)
                .active(true)
                .failedOtpAttempts(0)
                .lockedUntil(null)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
        otpService.generateAndSendOtp(request.getEmail(), OtpPurpose.REGISTER);

        return "User registered successfully. OTP sent to email.";
    }

    public String sendLoginOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

        if (!user.isEmailVerified()) {
            throw new RuntimeException("Email is not verified");
        }

        otpService.generateAndSendOtp(email, OtpPurpose.LOGIN);
        return "OTP sent successfully to email";
    }

    public String verifyRegistrationOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.validateOtp(email, otp, OtpPurpose.REGISTER);

        user.setEmailVerified(true);
        userRepository.save(user);

        return "Email verified successfully";
    }

    public AuthResponse verifyLoginOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.validateOtp(email, otp, OtpPurpose.LOGIN);

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}