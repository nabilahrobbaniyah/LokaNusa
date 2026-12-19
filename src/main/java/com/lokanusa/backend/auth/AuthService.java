package com.lokanusa.backend.auth;

import com.lokanusa.backend.user.User;
import com.lokanusa.backend.user.UserRepository;
import com.lokanusa.backend.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email sudah digunakan");
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username sudah digunakan");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.USER)
                .isBlocked(false)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
    }

    public void createStaff(
            RegisterRequest request,
            UserRole role
    ) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email sudah digunakan");
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username sudah digunakan");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .isBlocked(false)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
    }

    public boolean login(LoginRequest request) {

        return userRepository
                .findByEmail(request.getEmail())
                .map(user -> {

                    if (Boolean.TRUE.equals(user.getIsBlocked())) {
                        return false;
                    }

                    return passwordEncoder.matches(
                            request.getPassword(),
                            user.getPasswordHash()
                    );
                })
                .orElse(false);
    }

    public User findByEmail(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public boolean resetPassword(
            String email,
            String newPassword
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElse(null);

        if (user == null) {
            return false;
        }

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        return true;
    }
}