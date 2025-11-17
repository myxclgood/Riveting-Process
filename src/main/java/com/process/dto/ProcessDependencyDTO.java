package com.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Process Dependency DTO")
public class ProcessDependencyDTO {

    @Schema(description = "Dependency ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "Predecessor step ID is required")
    @Schema(description = "ID of the predecessor step", example = "1")
    private Long predecessorStepId;
}
