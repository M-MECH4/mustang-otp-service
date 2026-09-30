package com.mustang.otp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "MUSTANG OTP Microservice");
        status.put("status", "UP");
        status.put("timestamp", LocalDateTime.now().toString());
        status.put("endpoints", Map.of(
                "createOtp", "POST /api/otp/create",
                "verifyOtp", "POST /api/otp/verify",
                "health", "GET /api/otp/health"
        ));
        return ResponseEntity.ok(status);
    }
}
