package com.horizon.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMergeRequestRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;
}