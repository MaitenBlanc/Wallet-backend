package com.portfolio.wallet.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.portfolio.wallet.dto.AuthResponse;
import com.portfolio.wallet.dto.GoogleTokenDto;
import com.portfolio.wallet.dto.LoginRequest;
import com.portfolio.wallet.dto.RegisterRequest;
import com.portfolio.wallet.services.AuthService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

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
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request, HttpServletResponse httpResponse) {
        AuthResponse response = authService.login(request);

        // Configurar Cookie
        Cookie jwtCookie = new Cookie("jwt_token", response.token());
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge((60 * 60)); // Tiempo de vida: 1 hora.
        
        httpResponse.addCookie(jwtCookie);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginGoogle(@RequestBody GoogleTokenDto request) {
        AuthResponse response = authService.loginWithGoogle(request.token());
        return ResponseEntity.ok(response);
    }

}
