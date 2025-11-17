package com.example.searchapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Process card with combined details for dashboard view")
public class ProcessCardWithDetails {
    @Schema(description = "Process card ID")
    private Long id;
    
    @Schema(description = "Process card name")
    private String name;
    
    @Schema(description = "Process card description")
    private String description;
    
    @Schema(description = "Current status")
    private String status;
    
    @Schema(description = "Latest version")
    private String latestVersion;
    
    @Schema(description = "Owner")
    private String owner;
    
    @Schema(description = "Creation date")
    private LocalDateTime createdDate;
    
    @Schema(description = "Last update date")
    private LocalDateTime updatedDate;
    
    @Schema(description = "Start date")
    private LocalDateTime startDate;
    
    @Schema(description = "End date")
    private LocalDateTime endDate;
    
    @Schema(description = "Approval state")
    private String approvalState;
    
    @Schema(description = "Related documents count")
    private Long documentCount;
    
    @Schema(description = "Related ITP plans count")
    private Long itpPlanCount;
}
