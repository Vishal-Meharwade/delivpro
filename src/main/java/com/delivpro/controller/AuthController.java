// controller/AuthController.java
package com.delivpro.controller;

import com.delivpro.dto.request.CompleteProfileRequest;
import com.delivpro.dto.request.FirebaseAuthRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.AuthResponse;
import com.delivpro.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verify(
            @Valid @RequestBody FirebaseAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Login successful", authService.verifyFirebaseAndLogin(request)));
    }

    @PostMapping("/complete-profile")
    public ResponseEntity<ApiResponse<AuthResponse>> completeProfile(
            Authentication auth,
            @Valid @RequestBody CompleteProfileRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Profile updated", authService.completeProfile(userId, request)));
    }
}