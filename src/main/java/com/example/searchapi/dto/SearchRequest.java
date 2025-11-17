package com.example.searchapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Search request with filters, pagination and sorting")
public class SearchRequest {
    @Schema(description = "Filter by status", example = "ACTIVE")
    private String status;
    
    @Schema(description = "Filter by version", example = "1.0")
    private String version;
    
    @Schema(description = "Filter by owner", example = "john.doe")
    private String owner;
    
    @Schema(description = "Filter by start date (from)", example = "2024-01-01T00:00:00")
    private LocalDateTime startDate;
    
    @Schema(description = "Filter by end date (to)", example = "2024-12-31T23:59:59")
    private LocalDateTime endDate;
    
    @Schema(description = "Keyword search across text fields", example = "manufacturing")
    private String keyword;
    
    @Schema(description = "Page number (0-indexed)", example = "0", defaultValue = "0")
    private Integer page = 0;
    
    @Schema(description = "Page size", example = "10", defaultValue = "10")
    private Integer size = 10;
    
    @Schema(description = "Sort field", example = "createdDate")
    private String sortBy = "createdDate";
    
    @Schema(description = "Sort direction (ASC or DESC)", example = "DESC", defaultValue = "DESC")
    private String sortDirection = "DESC";
}
