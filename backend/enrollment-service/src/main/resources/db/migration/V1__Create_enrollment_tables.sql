-- V1: Create enrollment, certificate, review tables
-- Enrollment Service Database Schema

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enrollments table
CREATE TABLE enrollments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    course_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'COMPLETED', 'DROPPED', 'EXPIRED')),
    progress_percentage DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    completed_chapter_ids UUID[],
    current_chapter_id UUID,
    certificate_id UUID,
    enrolled_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    last_accessed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    UNIQUE(user_id, course_id)
);

-- Indexes for enrollments
CREATE INDEX idx_enrollment_user ON enrollments(user_id);
CREATE INDEX idx_enrollment_course ON enrollments(course_id);
CREATE INDEX idx_enrollment_status ON enrollments(status);
CREATE INDEX idx_enrollment_user_course ON enrollments(user_id, course_id);

-- Certificates table
CREATE TABLE certificates (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    course_id UUID NOT NULL,
    enrollment_id UUID NOT NULL UNIQUE,
    certificate_number VARCHAR(50) NOT NULL UNIQUE,
    pdf_url VARCHAR(500),
    issued_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    verification_hash VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID
);

-- Indexes for certificates
CREATE INDEX idx_certificate_user ON certificates(user_id);
CREATE INDEX idx_certificate_course ON certificates(course_id);
CREATE INDEX idx_certificate_number ON certificates(certificate_number);
CREATE INDEX idx_certificate_enrollment ON certificates(enrollment_id);

-- Reviews table
CREATE TABLE reviews (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    course_id UUID NOT NULL,
    user_id UUID NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    verified_purchase BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    UNIQUE(user_id, course_id)
);

-- Indexes for reviews
CREATE INDEX idx_review_course ON reviews(course_id);
CREATE INDEX idx_review_user ON reviews(user_id);
CREATE INDEX idx_review_user_course ON reviews(user_id, course_id);

-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_enrollments_updated_at
    BEFORE UPDATE ON enrollments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_certificates_updated_at
    BEFORE UPDATE ON certificates
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reviews_updated_at
    BEFORE UPDATE ON reviews
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Comments
COMMENT ON TABLE enrollments IS 'Student course enrollments and progress tracking';
COMMENT ON TABLE certificates IS 'Verified completion certificates';
COMMENT ON TABLE reviews IS 'Course reviews and ratings';