package corecap.march.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import corecap.march.dtos.*;
import corecap.march.dtos.Auth.AuthResponse;
import corecap.march.dtos.Auth.LoginRequest;
import corecap.march.dtos.Auth.OtpRequest;
import corecap.march.dtos.Auth.RefreshTokenRequest;
import corecap.march.dtos.Auth.ResetPasswordRequest;
import corecap.march.dtos.Auth.SendOtpRequest;
import corecap.march.dtos.Auth.UserRegistrationRequest;
import corecap.march.services.Impl.Auth.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserServiceImpl userService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserRegistrationRequest request) {
        String resp = userService.registerUser(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody OtpRequest request) {
        String resp = userService.verifyOtp(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest request) {
        JwtResponse resp = userService.loginUser(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody SendOtpRequest request) {
        String resp = userService.sendOtpForPasswordReset(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        String resp = userService.resetPassword(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> logout(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("No access token provided");
        }

        String accessToken = authHeader.substring(7);
        String refreshToken = body.get("refreshToken");
        System.out.println("================================" + refreshToken);

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body("No refresh token provided");
        }

        String resp = userService.logoutUser(accessToken, refreshToken);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        AuthResponse response = userService.refreshToken(request);
        return ResponseEntity.ok(response);
    }
}
