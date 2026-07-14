package com.portfolio.wallet.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.portfolio.wallet.dto.AuthResponse;
import com.portfolio.wallet.dto.GoogleTokenDto;
import com.portfolio.wallet.dto.LoginRequest;
import com.portfolio.wallet.dto.RegisterRequest;
import com.portfolio.wallet.services.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginGoogle(@RequestBody GoogleTokenDto request) {
        AuthResponse response = authService.loginWithGoogle(request.token());
        return ResponseEntity.ok(response);
    }

}
