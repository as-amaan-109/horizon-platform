package com.horizon.course.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewMergeRequestRequest {
    @NotNull
    private Boolean approved;

    @Size(max = 5000)
    private String reviewNotes;
}