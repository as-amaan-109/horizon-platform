package com.horizon.ai.repository;

import com.horizon.ai.entity.CareerPath;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CareerPathRepository extends JpaRepository<CareerPath, UUID> {

    List<CareerPath> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Page<CareerPath> findByUserId(UUID userId, Pageable pageable);

    List<CareerPath> findByDemandLevel(CareerPath.DemandLevel demandLevel);

    @Query("SELECT cp FROM CareerPath cp WHERE :skill MEMBER OF cp.skills")
    List<CareerPath> findBySkill(@Param("skill") String skill);
}