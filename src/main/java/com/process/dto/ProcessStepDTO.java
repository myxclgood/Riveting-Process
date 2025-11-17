package com.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "Process Step DTO")
public class ProcessStepDTO {

    @Schema(description = "Step ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Step name is required")
    @Schema(description = "Step name", example = "Data Processing")
    private String name;

    @Schema(description = "Step description")
    private String description;

    @NotNull(message = "Step order is required")
    @Schema(description = "Step order in the process", example = "1")
    private Integer stepOrder;

    @Valid
    @Schema(description = "List of parameters for this step")
    private List<ProcessParameterDTO> parameters = new ArrayList<>();

    @Valid
    @Schema(description = "List of dependencies for this step")
    private List<ProcessDependencyDTO> dependencies = new ArrayList<>();
}
