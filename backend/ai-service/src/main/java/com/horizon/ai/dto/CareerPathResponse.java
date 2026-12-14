package com.horizon.ai.dto;

import com.horizon.ai.entity.CareerPath;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerPathResponse {
    private UUID id;
    private String title;
    private String description;
    private List<String> skills;
    private List<UUID> courseIds;
    private Integer estimatedMonths;
    private CareerPath.SalaryRange salaryRange;
    private CareerPath.DemandLevel demandLevel;
    private LocalDateTime createdAt;
}