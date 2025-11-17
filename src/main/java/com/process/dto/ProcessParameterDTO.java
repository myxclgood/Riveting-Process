package com.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Process Parameter DTO")
public class ProcessParameterDTO {

    @Schema(description = "Parameter ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Parameter name is required")
    @Schema(description = "Parameter name", example = "input_file")
    private String name;

    @NotBlank(message = "Parameter type is required")
    @Schema(description = "Parameter type", example = "STRING")
    private String parameterType;

    @Schema(description = "Default value", example = "default.txt")
    private String defaultValue;

    @NotNull(message = "Required flag is required")
    @Schema(description = "Whether parameter is required", example = "true")
    private Boolean required;

    @Schema(description = "Parameter description")
    private String description;
}
