package com.bank.authservice.service;

import com.bank.authservice.entity.Otp;
import com.bank.authservice.enums.OtpPurpose;
import com.bank.authservice.exception.InvalidOtpException;
import com.bank.authservice.repository.OtpRepository;
import com.bank.authservice.util.OtpGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final EmailService emailService;

    public void generateAndSendOtp(String email, OtpPurpose purpose) {
        String otpCode = OtpGenerator.generateOtp();

        Otp otp = Otp.builder()
                .email(email)
                .otpCode(otpCode)
                .purpose(purpose)
                .used(false)
                .attempts(0)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .build();

        otpRepository.save(otp);
        emailService.sendOtpMail(email, otpCode);
    }

    public void validateOtp(String email, String enteredOtp, OtpPurpose purpose) {
        Otp otp = otpRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByCreatedAtDesc(email, purpose)
                .orElseThrow(() -> new InvalidOtpException("No active OTP found"));

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidOtpException("OTP has expired");
        }

        if (!otp.getOtpCode().equals(enteredOtp)) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpRepository.save(otp);
            throw new InvalidOtpException("Invalid OTP");
        }

        otp.setUsed(true);
        otpRepository.save(otp);
    }
}