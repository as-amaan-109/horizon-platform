package com.horizon.enrollment.repository;

import com.horizon.enrollment.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, UUID> {

    Optional<Certificate> findByCertificateNumber(String certificateNumber);

    Optional<Certificate> findByEnrollmentId(UUID enrollmentId);

    Optional<Certificate> findByUserIdAndCourseId(UUID userId, UUID courseId);

    boolean existsByCertificateNumber(String certificateNumber);
}