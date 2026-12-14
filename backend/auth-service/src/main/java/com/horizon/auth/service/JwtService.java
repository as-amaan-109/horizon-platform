package com.horizon.auth.service;

import com.horizon.auth.config.JwtConfig;
import com.horizon.auth.entity.User;
import com.horizon.shared.exception.HorizonException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtConfig jwtConfig;

    public String generateAccessToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtConfig.getExpiration());
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .claim("userId", user.getId().toString())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(jwtConfig.getSigningKey())
                .compact();
    }

    public String generateRefreshToken() {
        return Jwts.builder()
                .subject("refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtConfig.getRefreshExpiration()))
                .signWith(jwtConfig.getSigningKey())
                .compact();
    }

    public String generatePasswordResetToken(UUID userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 3600000); // 1 hour
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "password_reset")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(jwtConfig.getSigningKey())
                .compact();
    }

    public UUID validatePasswordResetToken(String token) {
        try {
            String subject = Jwts.parser()
                    .verifyWith((SecretKey) jwtConfig.getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();

            String type = Jwts.parser()
                    .verifyWith((SecretKey) jwtConfig.getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("type", String.class);

            if (!"password_reset".equals(type)) {
                throw HorizonException.tokenInvalid();
            }

            return UUID.fromString(subject);
        } catch (Exception e) {
            throw HorizonException.tokenInvalid();
        }
    }

    public boolean validateToken(String token) {
        return jwtConfig.validateToken(token);
    }

    public String getSubject(String token) {
        return jwtConfig.getSubject(token);
    }

    public String getRole(String token) {
        return jwtConfig.getRole(token);
    }

    public UUID getUserId(String token) {
        String userId = jwtConfig.getUserId(token);
        return UUID.fromString(userId);
    }

    public long getExpiration() {
        return jwtConfig.getExpiration();
    }

    public long getRefreshExpiration() {
        return jwtConfig.getRefreshExpiration();
    }
}