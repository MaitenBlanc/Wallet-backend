package com.portfolio.wallet.services;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.portfolio.wallet.dto.AuthResponse;
import com.portfolio.wallet.dto.LoginRequest;
import com.portfolio.wallet.dto.RegisterRequest;
import com.portfolio.wallet.models.User;
import com.portfolio.wallet.repositories.UserRepository;
import com.portfolio.wallet.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // Inyectar el Client ID de Google desde properties
    @Value("${google.client.id}")
    private String googleClientId;

    // Registro de usuario por formulario
    public AuthResponse register(RegisterRequest request) {
        // Verificar si el usuario existe
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Crear un nuevo usuario
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        // Guardar el usuario en la DB
        userRepository.save(user);

        // Generar un token JWT para el usuario registrado
        String jwt = jwtService.generateToken(user);

        return new AuthResponse(jwt);
    }

    // Login por formulario
    public AuthResponse login(LoginRequest request) {
        // Autenticar al usuario
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()));

        // Obtener el usuario de la DB
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generar un token JWT para el usuario autenticado
        String jwt = jwtService.generateToken(user);

        return new AuthResponse(jwt);
    }

    public AuthResponse loginWithGoogle(String googleToken) {
        try {
            // Configurar el verificador de tokens de Google
            NetHttpTransport transport = new NetHttpTransport();
            JsonFactory jsonFactory = GsonFactory.getDefaultInstance();

            // Configurar el verificador con el Client ID oficial
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(transport, jsonFactory)
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            // Verificar el token recibido
            GoogleIdToken idToken = verifier.verify(googleToken);

            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();

                // Obtener información del usuario desde el payload
                String email = payload.getEmail();
                String name = (String) payload.get("name");

                // Buscar o crear el usuario en la DB
                User user = userRepository.findByEmail(email).orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setName(name);
                    // Generar una contraseña aleatoria por loguearse con Google
                    newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                    return userRepository.save(newUser);
                });

                // Generar un token JWT para el usuario autenticado
                String jwt = jwtService.generateToken(user);

                return new AuthResponse(jwt);
            } else {
                throw new RuntimeException("Invalid Google token");
            }
        } catch (Exception e) {
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }
}
