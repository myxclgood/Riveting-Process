package com.example.searchapi.controller;

import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.dto.SearchRequest;
import com.example.searchapi.entity.Document;
import com.example.searchapi.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Search APIs for Documents")
public class DocumentController {
    private final DocumentService documentService;

    @GetMapping("/search")
    @Operation(
        summary = "Search documents",
        description = "Search documents with filters, pagination, and sorting support",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Successful operation",
                content = @Content(schema = @Schema(implementation = PageResponse.class))
            )
        }
    )
    public ResponseEntity<PageResponse<Document>> searchDocuments(
        @Parameter(description = "Filter by status") @RequestParam(required = false) String status,
        @Parameter(description = "Filter by version") @RequestParam(required = false) String version,
        @Parameter(description = "Filter by owner") @RequestParam(required = false) String owner,
        @Parameter(description = "Filter by start date (from)") @RequestParam(required = false) LocalDateTime startDate,
        @Parameter(description = "Filter by end date (to)") @RequestParam(required = false) LocalDateTime endDate,
        @Parameter(description = "Keyword search") @RequestParam(required = false) String keyword,
        @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") Integer page,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size,
        @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdDate") String sortBy,
        @Parameter(description = "Sort direction (ASC/DESC)") @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        SearchRequest request = new SearchRequest();
        request.setStatus(status);
        request.setVersion(version);
        request.setOwner(owner);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setKeyword(keyword);
        request.setPage(page);
        request.setSize(size);
        request.setSortBy(sortBy);
        request.setSortDirection(sortDirection);
        
        PageResponse<Document> response = documentService.search(request);
        return ResponseEntity.ok(response);
    }
}
