package com.mustang.otp.service;

import com.mustang.otp.dto.OtpResponse;
import com.mustang.otp.entity.OtpRecord;
import com.mustang.otp.repository.OtpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    private static final Logger logger = LoggerFactory.getLogger(OtpService.class);

    private final OtpRepository otpRepository;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.expiration.minutes:5}")
    private int expirationMinutes;

    @Autowired
    public OtpService(OtpRepository otpRepository, EmailService emailService) {
        this.otpRepository = otpRepository;
        this.emailService = emailService;
    }

    @Transactional
    public OtpResponse generateAndSendOtp(String userId, String userRole, String email) {
        if (userId == null || userId.trim().isEmpty()) {
            return OtpResponse.failure("User ID cannot be empty");
        }
        if (userRole == null || userRole.trim().isEmpty()) {
            return OtpResponse.failure("User role cannot be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            return OtpResponse.failure("Email cannot be empty");
        }

        userId = userId.trim();
        userRole = userRole.trim();
        email = email.trim();

        // Generate 6 digit numeric OTP
        int number = secureRandom.nextInt(1_000_000);
        String otpCode = String.format("%06d", number);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(expirationMinutes);

        OtpRecord record = new OtpRecord(userId, userRole, email, otpCode, now, expiresAt);
        otpRepository.save(record);
        logger.info("Saved OTP record ID {} for user {} ({})", record.getId(), userId, userRole);

        // Send email
        emailService.sendOtpEmail(email, otpCode, expirationMinutes);

        return OtpResponse.success("OTP sent successfully to " + email);
    }

    @Transactional
    public OtpResponse verifyOtp(String userId, String userRole, String otpCode) {
        if (userId == null || userId.trim().isEmpty()) {
            return OtpResponse.failure("User ID cannot be empty");
        }
        if (userRole == null || userRole.trim().isEmpty()) {
            return OtpResponse.failure("User role cannot be empty");
        }
        if (otpCode == null || otpCode.trim().isEmpty()) {
            return OtpResponse.failure("OTP code cannot be empty");
        }

        userId = userId.trim();
        userRole = userRole.trim();
        otpCode = otpCode.trim();

        Optional<OtpRecord> recordOpt = otpRepository
                .findTopByUserIdIgnoreCaseAndUserRoleIgnoreCaseAndOtpCodeAndVerifiedFalseOrderByCreatedAtDesc(
                        userId, userRole, otpCode);

        if (recordOpt.isEmpty()) {
            logger.warn("Invalid OTP attempt for user {} ({})", userId, userRole);
            return OtpResponse.failure("Invalid or expired OTP");
        }

        OtpRecord record = recordOpt.get();

        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            logger.warn("Expired OTP attempt for user {} ({})", userId, userRole);
            return OtpResponse.failure("OTP has expired");
        }

        if (record.isVerified()) {
            logger.warn("Already verified OTP attempt for user {} ({})", userId, userRole);
            return OtpResponse.failure("OTP has already been used");
        }

        record.setVerified(true);
        record.setVerifiedAt(LocalDateTime.now());
        otpRepository.save(record);
        logger.info("OTP verified successfully for user {} ({})", userId, userRole);

        return OtpResponse.success("OTP verified successfully");
    }
}
