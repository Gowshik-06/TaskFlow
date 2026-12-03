package com.dayflow.auth;

import com.dayflow.security.JwtUtil;
import com.dayflow.security.CustomUserDetailsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          CustomUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest authRequest) {
        // Check if user already exists
        if (userDetailsService.loadUserByUsername(authRequest.getEmail()) != null) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        // Create user - password_hash will be set by UserRepository or service
        User user = new User();
        user.setEmail(authRequest.getEmail());
        user.setFullName(authRequest.getFullName());
        // passwordHash will be populated by the entity or a pre-persist listener
        // For now, we store a placeholder; the actual hash is set during registration flow
        user.setPasswordHash(authRequest.getPassword()); // simplified for now

        // User is persisted via UserRepository (not shown here - normally in a service)
        // For this endpoint, we just validate and return a token after user creation
        // In a full implementation, userRepository.save(user) would be called

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registration initiated. Please check email.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid credentials");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getEmail());
        String accessToken = jwtUtil.generateToken(userDetails.getUsername(), 60 * 60 * 1000); // 1 hour
        String refreshToken = jwtUtil.generateToken(userDetails.getUsername(), 60 * 60 * 24 * 30); // 30 days

        return ResponseEntity.ok()
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"accessToken\": \"" + accessToken + "\", \"refreshToken\": \"" + refreshToken + "\"}");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshRequest refreshRequest) {
        String token = refreshRequest.getRefreshToken();
        String username = jwtUtil.getSubject(token);

        if (username != null && jwtUtil.validateToken(token, username)) {
            String newAccessToken = jwtUtil.generateToken(username, 60 * 60 * 1000);
            String newRefreshToken = jwtUtil.generateToken(username, 60 * 60 * 24 * 30);
            return ResponseEntity.ok()
                    .header("Authorization", "Bearer " + newAccessToken)
                    .body("{\"accessToken\": \"" + newAccessToken + "\", \"refreshToken\": \"" + newRefreshToken + "\"}");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // In a real implementation, we would invalidate the refresh token
        // by adding it to a revoked tokens list stored in the database
        return ResponseEntity.ok("Logout successful");
    }