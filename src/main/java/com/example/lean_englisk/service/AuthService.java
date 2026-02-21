package com.example.lean_englisk.service;

import com.example.lean_englisk.dto.auth.AuthResponse;
import com.example.lean_englisk.dto.auth.LoginRequest;
import com.example.lean_englisk.dto.auth.RegisterRequest;
import com.example.lean_englisk.exception.DuplicateResourceException;
import com.example.lean_englisk.exception.ResourceNotFoundException;
import com.example.lean_englisk.model.User;
import com.example.lean_englisk.repository.UserRepository;
import com.example.lean_englisk.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .targetScore(request.getTargetScore())
                .themePreference(request.getThemePreference() != null ? request.getThemePreference() : "adult")
                .build();

        user = userRepository.save(user);
        String token = tokenProvider.generateToken(user.getId(), user.getRole());

        return toAuthResponse(user, token);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(user.getId(), user.getRole());
        return toAuthResponse(user, token);
    }

    public AuthResponse getCurrentUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user, null);
    }

    private AuthResponse toAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .targetScore(user.getTargetScore())
                .themePreference(user.getThemePreference())
                .build();
    }
}
