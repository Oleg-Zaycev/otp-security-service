package com.example.otp.controller;

import com.example.otp.dto.ConfigUpdateRequest;
import com.example.otp.dto.UserDto;
import com.example.otp.model.OtpConfig;
import com.example.otp.service.AdminService;
import com.example.otp.service.ConfigService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final ConfigService configService;
    private final AdminService adminService;

    public AdminController(ConfigService configService, AdminService adminService) {
        this.configService = configService;
        this.adminService = adminService;
    }

    @GetMapping("/config")
    public ResponseEntity<OtpConfig> getConfig() {
        return ResponseEntity.ok(configService.get());
    }

    @PatchMapping("/config")
    public ResponseEntity<Void> updateConfig(@Valid @RequestBody ConfigUpdateRequest request) {
        configService.update(request.codeLength(), request.expirationSeconds());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getUsers() {
        return ResponseEntity.ok(adminService.getAllNonAdmins());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok().build();
    }
}
