package com.moviereservation.service;

import com.moviereservation.dto.request.*;
import com.moviereservation.dto.response.AuthResponse;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.*;
import com.moviereservation.repository.UserRepository;
import com.moviereservation.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authManager;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw CustomException.conflict("Username already taken");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw CustomException.conflict("Email already in use");
        }
        User user = User.builder()
            .username(req.getUsername())
            .email(req.getEmail())
            .password(passwordEncoder.encode(req.getPassword()))
            .role(Role.ROLE_USER)
            .build();
        userRepository.save(user);
        String token = tokenProvider.generateToken(user.getUsername());
        return new AuthResponse(token, user.getUsername(), user.getEmail(),
                                user.getRole().name(), user.getId());
    }

    public AuthResponse login(LoginRequest req) {
        try {
            Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );
            User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> CustomException.notFound("User not found"));
            String token = tokenProvider.generateToken(user.getUsername());
            return new AuthResponse(token, user.getUsername(), user.getEmail(),
                                    user.getRole().name(), user.getId());
        } catch (BadCredentialsException e) {
            throw CustomException.badRequest("Invalid username or password");
        }
    }
}
