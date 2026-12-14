package com.horizon.auth.dto;

import com.horizon.auth.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {
    private UUID id;
    private String email;
    private String name;
    private String avatarUrl;
    private User.Role role;
    private User.AuthProvider provider;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
}