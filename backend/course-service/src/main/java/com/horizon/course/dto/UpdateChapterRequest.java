package com.horizon.course.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateChapterRequest {
    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    @PositiveOrZero
    private Integer duration;

    private Boolean isFree;
}