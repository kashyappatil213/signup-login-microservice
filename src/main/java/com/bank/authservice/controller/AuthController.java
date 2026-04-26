package com.bank.authservice.controller;

import com.bank.authservice.dto.*;
import com.bank.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse register(@Valid @RequestBody RegisterRequest request) {
        return new ApiResponse(authService.register(request));
    }

    @PostMapping("/send-otp")
    public ApiResponse sendOtp(@Valid @RequestBody SendOtpRequest request) {
        return new ApiResponse(authService.sendLoginOtp(request.getEmail()));
    }

    @PostMapping("/verify-registration-otp")
    public ApiResponse verifyRegistrationOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return new ApiResponse(authService.verifyRegistrationOtp(request.getEmail(), request.getOtp()));
    }

    @PostMapping("/verify-otp")
    public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return authService.verifyLoginOtp(request.getEmail(), request.getOtp());
    }
}