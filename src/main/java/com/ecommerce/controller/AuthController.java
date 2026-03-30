package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.AuthDto;
import com.ecommerce.model.User;
import com.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> register(@Valid @RequestBody AuthDto.RegisterRequest req) {
        AuthDto.AuthResponse res = authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(res, "Registration successful!"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> login(@Valid @RequestBody AuthDto.LoginRequest req) {
        AuthDto.AuthResponse res = authService.login(req);
        return ResponseEntity.ok(ApiResponse.success(res, "Login successful!"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getMe(@AuthenticationPrincipal User user) {
        User fullUser = authService.getMe(user.getId());
        return ResponseEntity.ok(ApiResponse.success(fullUser));
    }

    @PutMapping("/update-profile")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody AuthDto.UpdateProfileRequest req) {
        User updated = authService.updateProfile(user.getId(), req);
        return ResponseEntity.ok(ApiResponse.success(updated, "Profile updated."));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AuthDto.ChangePasswordRequest req) {
        authService.changePassword(user.getId(), req);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully."));
    }

    @GetMapping("/verify-referral/{code}")
    public ResponseEntity<ApiResponse<Object>> verifyReferral(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(authService.verifyReferral(code)));
    }
}
