-- V1: Create course, chapter, chapter_content, fork, merge_request tables
-- Course Service Database Schema

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Courses table
CREATE TABLE courses (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    thumbnail_url VARCHAR(500),
    category VARCHAR(100),
    level VARCHAR(20) NOT NULL DEFAULT 'BEGINNER' CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED', 'PENDING_REVIEW')),
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    instructor_id UUID NOT NULL,
    enrollment_count INTEGER NOT NULL DEFAULT 0,
    rating DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    review_count INTEGER NOT NULL DEFAULT 0,
    estimated_hours INTEGER,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    published_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Indexes for courses
CREATE INDEX idx_course_instructor ON courses(instructor_id);
CREATE INDEX idx_course_status ON courses(status);
CREATE INDEX idx_course_category ON courses(category);
CREATE INDEX idx_course_level ON courses(level);
CREATE INDEX idx_course_published ON courses(published_at);
CREATE INDEX idx_course_search ON courses USING GIN (to_tsvector('english', title || ' ' || description));

-- Course tags (element collection)
CREATE TABLE course_tags (
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    tag VARCHAR(50) NOT NULL,
    PRIMARY KEY (course_id, tag)
);

-- Course requirements (element collection)
CREATE TABLE course_requirements (
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    requirement VARCHAR(200) NOT NULL,
    PRIMARY KEY (course_id, requirement)
);

-- Course learning outcomes (element collection)
CREATE TABLE course_learning_outcomes (
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    outcome VARCHAR(200) NOT NULL,
    PRIMARY KEY (course_id, outcome)
);

-- Chapters table
CREATE TABLE chapters (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    order_index INTEGER NOT NULL DEFAULT 0,
    duration INTEGER NOT NULL DEFAULT 0,
    is_free BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Indexes for chapters
CREATE INDEX idx_chapter_course ON chapters(course_id);
CREATE INDEX idx_chapter_order ON chapters(course_id, order_index);

-- Chapter contents table
CREATE TABLE chapter_contents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    chapter_id UUID NOT NULL REFERENCES chapters(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('VIDEO', 'TEXT', 'QUIZ', 'ASSIGNMENT', 'CODE', 'PDF', 'EMBED')),
    title VARCHAR(200) NOT NULL,
    content TEXT,
    order_index INTEGER NOT NULL DEFAULT 0,
    duration INTEGER NOT NULL DEFAULT 0,
    video_url VARCHAR(500),
    video_duration INTEGER,
    metadata JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Indexes for chapter_contents
CREATE INDEX idx_content_chapter ON chapter_contents(chapter_id);
CREATE INDEX idx_content_order ON chapter_contents(chapter_id, order_index);

-- Forks table
CREATE TABLE forks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    original_course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    forked_course_id UUID NOT NULL UNIQUE REFERENCES courses(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'MERGED', 'ABANDONED')),
    changes_summary TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID
);

-- Indexes for forks
CREATE INDEX idx_fork_original ON forks(original_course_id);
CREATE INDEX idx_fork_user ON forks(user_id);
CREATE INDEX idx_fork_status ON forks(status);
CREATE INDEX idx_fork_forked_course ON forks(forked_course_id);

-- Merge requests table
CREATE TABLE merge_requests (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    fork_id UUID NOT NULL REFERENCES forks(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'MERGED')),
    reviewer_id UUID,
    reviewed_at TIMESTAMP,
    review_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID
);

-- Indexes for merge_requests
CREATE INDEX idx_merge_request_fork ON merge_requests(fork_id);
CREATE INDEX idx_merge_request_status ON merge_requests(status);
CREATE INDEX idx_merge_request_reviewer ON merge_requests(reviewer_id);

-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_courses_updated_at
    BEFORE UPDATE ON courses
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_chapters_updated_at
    BEFORE UPDATE ON chapters
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_chapter_contents_updated_at
    BEFORE UPDATE ON chapter_contents
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_forks_updated_at
    BEFORE UPDATE ON forks
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_merge_requests_updated_at
    BEFORE UPDATE ON merge_requests
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Comments
COMMENT ON TABLE courses IS 'Course catalog with chapters and content';
COMMENT ON TABLE chapters IS 'Course chapters containing learning content';
COMMENT ON TABLE chapter_contents IS 'Individual content items within chapters';
COMMENT ON TABLE forks IS 'User forks of published courses for collaboration';
COMMENT ON TABLE merge_requests IS 'Merge requests to contribute fork changes back to original course';