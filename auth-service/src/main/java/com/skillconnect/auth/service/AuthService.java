package com.skillconnect.auth.service;

import com.skillconnect.auth.dto.AuthResponse;
import com.skillconnect.auth.dto.LoginRequest;
import com.skillconnect.auth.dto.RegisterRequest;
import com.skillconnect.auth.exception.ApiException;
import com.skillconnect.auth.model.Role;
import com.skillconnect.auth.model.User;
import com.skillconnect.auth.repository.UserRepository;
import com.skillconnect.auth.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.users = users;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    /** Public registration always creates a STUDENT. Admins are created by the seeder. */
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setRole(Role.STUDENT);
        return toResponse(users.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = users.findByEmail(email)
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password"));
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        String token = jwtUtil.generate(user.getId(), user.getEmail(), user.getName(), user.getRole().name());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }
}
