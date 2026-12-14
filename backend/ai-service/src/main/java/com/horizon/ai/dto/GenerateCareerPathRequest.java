package com.horizon.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateCareerPathRequest {
    @NotBlank
    @Size(max = 200)
    private String currentRole;

    @NotBlank
    @Size(max = 200)
    private String targetRole;

    @NotNull
    private List<String> currentSkills;

    private List<String> interests;

    @Positive
    private Integer timeCommitment = 10;

    public String getPrompt() {
        return String.format("Create career path from %s to %s", currentRole, targetRole);
    }
}