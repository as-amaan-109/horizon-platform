package com.horizon.enrollment.dto;

import com.horizon.enrollment.entity.Certificate;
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
public class CertificateResponse {
    private UUID id;
    private UUID userId;
    private UUID courseId;
    private UUID enrollmentId;
    private String certificateNumber;
    private String pdfUrl;
    private LocalDateTime issuedAt;
    private LocalDateTime verifiedAt;
    private String verificationHash;
    private LocalDateTime createdAt;
}