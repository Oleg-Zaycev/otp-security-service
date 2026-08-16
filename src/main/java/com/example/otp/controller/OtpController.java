package com.example.otp.controller;

import com.example.otp.dto.OtpGenerateRequest;
import com.example.otp.dto.OtpValidateRequest;
import com.example.otp.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generate(
            @Valid @RequestBody OtpGenerateRequest request,
            HttpServletRequest httpRequest) {

        int userId = (Integer) httpRequest.getAttribute("userId");
        String code = otpService.generate(userId, request);
        return ResponseEntity.ok(Map.of("code", code));
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Boolean>> validate(
            @Valid @RequestBody OtpValidateRequest request,
            HttpServletRequest httpRequest) {

        int userId = (Integer) httpRequest.getAttribute("userId");
        boolean valid = otpService.validate(userId, request);
        return ResponseEntity.ok(Map.of("valid", valid));
    }
}
