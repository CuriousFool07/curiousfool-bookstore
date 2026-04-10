package com.curiousfool.bookstore.service;

import com.curiousfool.bookstore.config.JwtUtil;
import com.curiousfool.bookstore.dto.LoginRequest;
import com.curiousfool.bookstore.dto.RegisterRequest;
import com.curiousfool.bookstore.model.User;
import com.curiousfool.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service handling user authentication: registration and login.
 */
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Register a new user.
     * Throws RuntimeException if email is already taken.
     */
    public Map<String, Object> register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        // Build and persist new user with hashed password
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        // Return user info and JWT token
        return buildAuthResponse(savedUser);
    }

    /**
     * Authenticate an existing user.
     * Throws RuntimeException on invalid credentials.
     */
    public Map<String, Object> login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Verify password against BCrypt hash
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    /**
     * Build the authentication response containing JWT token and user info.
     */
    private Map<String, Object> buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("userId", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        return response;
    }
}
