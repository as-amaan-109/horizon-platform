package com.horizon.course.repository;

import com.horizon.course.entity.MergeRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MergeRequestRepository extends JpaRepository<MergeRequest, UUID> {

    List<MergeRequest> findByForkId(UUID forkId);

    List<MergeRequest> findByReviewerId(UUID reviewerId);

    Page<MergeRequest> findByReviewerId(UUID reviewerId, Pageable pageable);

    Page<MergeRequest> findByStatus(MergeRequest.Status status, Pageable pageable);

    Optional<MergeRequest> findByForkIdAndStatus(UUID forkId, MergeRequest.Status status);

    long countByReviewerIdAndStatus(UUID reviewerId, MergeRequest.Status status);
}