package com.horizon.auth.service;

import com.horizon.auth.dto.*;
import com.horizon.auth.entity.RefreshToken;
import com.horizon.auth.entity.User;
import com.horizon.auth.repository.RefreshTokenRepository;
import com.horizon.auth.repository.UserRepository;
import com.horizon.shared.exception.HorizonException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw HorizonException.conflict("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .role(User.Role.STUDENT)
                .provider(User.AuthProvider.LOCAL)
                .emailVerified(false)
                .build();

        user = userRepository.save(user);

        // Send verification email
        emailService.sendVerificationEmail(user.getEmail(), user.getId());

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> HorizonException.unauthorized("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw HorizonException.unauthorized("Invalid credentials");
        }

        if (!user.getEmailVerified()) {
            throw HorizonException.unauthorized("Please verify your email first");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponse oauthLogin(OAuthLoginRequest request) {
        Optional<User> existingUser = userRepository.findByProviderAndProviderId(
                request.getProvider(), request.getProviderId());

        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
        } else {
            // Check if email exists with different provider
            Optional<User> emailUser = userRepository.findByEmail(request.getEmail());
            if (emailUser.isPresent()) {
                User existing = emailUser.get();
                if (!existing.getProvider().equals(request.getProvider())) {
                    throw HorizonException.conflict(
                            "An account with this email exists using " + existing.getProvider() + " login");
                }
            }

            user = User.builder()
                    .email(request.getEmail())
                    .name(request.getName())
                    .avatarUrl(request.getAvatarUrl())
                    .provider(request.getProvider())
                    .providerId(request.getProviderId())
                    .emailVerified(true)
                    .role(User.Role.STUDENT)
                    .lastLoginAt(LocalDateTime.now())
                    .build();

            user = userRepository.save(user);
        }

        return buildAuthResponse(user);
    }

    public AuthResponse refreshToken(String refreshToken) {
        RefreshToken tokenEntity = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> HorizonException.tokenInvalid());

        if (!tokenEntity.isValid()) {
            throw HorizonException.tokenExpired();
        }

        User user = tokenEntity.getUser();
        return buildAuthResponse(user);
    }

    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    token.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                });
    }

    public void logoutAllDevices(UUID userId) {
        refreshTokenRepository.revokeAllUserTokens(userId, LocalDateTime.now());
    }

    public void verifyEmail(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> HorizonException.notFound("User not found"));
        user.setEmailVerified(true);
        userRepository.save(user);
    }

    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> HorizonException.notFound("User not found"));

        if (user.getProvider() != User.AuthProvider.LOCAL) {
            throw HorizonException.conflict("Password reset not available for OAuth accounts");
        }

        // Generate reset token (in production, use a separate table with expiry)
        String resetToken = jwtService.generatePasswordResetToken(user.getId());
        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
    }

    public void resetPassword(PasswordResetRequest request) {
        UUID userId = jwtService.validatePasswordResetToken(request.getToken());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> HorizonException.notFound("User not found"));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens for security
        refreshTokenRepository.revokeAllUserTokens(userId, LocalDateTime.now());
    }

    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> HorizonException.notFound("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw HorizonException.unauthorized("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public UserProfile getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> HorizonException.notFound("User not found"));

        return UserProfile.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .provider(user.getProvider())
                .emailVerified(user.getEmailVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserProfile updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> HorizonException.notFound("User not found"));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        userRepository.save(user);
        return getProfile(userId);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken();

        // Save refresh token
        RefreshToken tokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiration() / 1000))
                .build();
        refreshTokenRepository.save(tokenEntity);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getExpiration())
                .user(UserProfile.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .name(user.getName())
                        .avatarUrl(user.getAvatarUrl())
                        .role(user.getRole())
                        .provider(user.getProvider())
                        .emailVerified(user.getEmailVerified())
                        .createdAt(user.getCreatedAt())
                        .build())
                .build();
    }
}