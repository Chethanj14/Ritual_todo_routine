package com.ritualtodo.controller;

import com.ritualtodo.dto.AuthResponse;
import com.ritualtodo.dto.LoginRequest;
import com.ritualtodo.dto.SignupRequest;
import com.ritualtodo.dto.UserDTO;
import com.ritualtodo.entity.User;
import com.ritualtodo.security.JWTUtil;
import com.ritualtodo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JWTUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JWTUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    /** POST /api/auth/signup — register new user and return JWT. */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        try {
            User user = userService.createUser(request);
            String token = jwtUtil.generateToken(user.getId(), user.getEmail());
            UserDTO userDTO = new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getCategory().name());
            return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, userDTO));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid category value"));
        }
    }

    /** POST /api/auth/login — authenticate and return JWT. */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userService.findByEmail(request.email());
            if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid email or password"));
            }
            String token = jwtUtil.generateToken(user.getId(), user.getEmail());
            UserDTO userDTO = new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getCategory().name());
            return ResponseEntity.ok(new AuthResponse(token, userDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }
    }
}
