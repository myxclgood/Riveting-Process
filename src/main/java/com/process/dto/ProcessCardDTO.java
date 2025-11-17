package com.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "Process Card DTO")
public class ProcessCardDTO {

    @Schema(description = "Process Card ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Process card name is required")
    @Schema(description = "Process card name", example = "Data Pipeline")
    private String name;

    @Schema(description = "Process card description")
    private String description;

    @Schema(description = "Process card version", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer version;

    @Schema(description = "Process card status (DRAFT, PUBLISHED, ARCHIVED)", example = "DRAFT")
    private String status;

    @Valid
    @Schema(description = "List of steps in the process")
    private List<ProcessStepDTO> steps = new ArrayList<>();

    @Schema(description = "Created timestamp", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Updated timestamp", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
