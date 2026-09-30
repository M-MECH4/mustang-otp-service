package com.mustang.otp.controller;

import com.mustang.otp.dto.CreateOtpRequest;
import com.mustang.otp.dto.OtpResponse;
import com.mustang.otp.dto.VerifyOtpRequest;
import com.mustang.otp.service.OtpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "*")
public class OtpController {

    private static final Logger logger = LoggerFactory.getLogger(OtpController.class);

    private final OtpService otpService;

    @Autowired
    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/create")
    public ResponseEntity<OtpResponse> createOtp(@RequestBody CreateOtpRequest request) {
        logger.info("Received OTP create request for userId={}, role={}, email={}",
                request.getUserid(), request.getUserrole(), request.getEmail());

        if (request.getUserid() == null || request.getUserrole() == null || request.getEmail() == null) {
            return ResponseEntity.badRequest().body(OtpResponse.failure("userid, userrole, and email are required"));
        }

        try {
            OtpResponse response = otpService.generateAndSendOtp(
                    request.getUserid(),
                    request.getUserrole(),
                    request.getEmail()
            );

            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            logger.error("Error creating OTP: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(OtpResponse.failure("Internal server error: " + e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<OtpResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {
        logger.info("Received OTP verify request for userId={}, role={}, otpCode={}",
                request.getUserid(), request.getUserrole(), request.getOtpCode());

        if (request.getUserid() == null || request.getUserrole() == null || request.getOtpCode() == null) {
            return ResponseEntity.badRequest().body(OtpResponse.failure("userid, userrole, and otpCode are required"));
        }

        try {
            OtpResponse response = otpService.verifyOtp(
                    request.getUserid(),
                    request.getUserrole(),
                    request.getOtpCode()
            );

            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            logger.error("Error verifying OTP: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(OtpResponse.failure("Internal server error: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<OtpResponse> health() {
        return ResponseEntity.ok(OtpResponse.success("MUSTANG OTP Microservice is healthy and running"));
    }
}
