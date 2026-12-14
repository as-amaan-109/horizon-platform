package com.horizon.assessment.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CreateOptionRequest {
    @NotBlank
    @Size(max = 500)
    private String text;

    @NotNull
    private Boolean isCorrect = false;

    private Integer orderIndex;

    @Size(max = 1000)
    private String explanation;
}