package com.process.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.process.dto.ProcessCardDTO;
import com.process.service.ProcessCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/process-cards")
@RequiredArgsConstructor
@Tag(name = "Process Cards", description = "Process Card management APIs")
public class ProcessCardController {

    private final ProcessCardService processCardService;

    @PostMapping
    @Operation(summary = "Create a new process card", description = "Creates a new process card with steps, parameters, and dependencies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Process card created successfully",
                    content = @Content(schema = @Schema(implementation = ProcessCardDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or validation error")
    })
    public ResponseEntity<ProcessCardDTO> createProcessCard(
            @Valid @RequestBody ProcessCardDTO processCardDTO) {
        ProcessCardDTO created = processCardService.createProcessCard(processCardDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a process card by ID", description = "Retrieves a process card with all its steps, parameters, and dependencies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Process card found",
                    content = @Content(schema = @Schema(implementation = ProcessCardDTO.class))),
            @ApiResponse(responseCode = "404", description = "Process card not found")
    })
    public ResponseEntity<ProcessCardDTO> getProcessCardById(
            @Parameter(description = "Process card ID") @PathVariable Long id) {
        ProcessCardDTO card = processCardService.getProcessCardById(id);
        return ResponseEntity.ok(card);
    }

    @GetMapping
    @Operation(summary = "Get all process cards", description = "Retrieves a paginated list of all process cards")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Process cards retrieved successfully")
    })
    public ResponseEntity<IPage<ProcessCardDTO>> getAllProcessCards(
            @Parameter(description = "Page number (starting from 1)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {
        IPage<ProcessCardDTO> cards = processCardService.getAllProcessCards(page, size);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a process card", description = "Updates an existing process card and all its nested entities")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Process card updated successfully",
                    content = @Content(schema = @Schema(implementation = ProcessCardDTO.class))),
            @ApiResponse(responseCode = "404", description = "Process card not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input or validation error")
    })
    public ResponseEntity<ProcessCardDTO> updateProcessCard(
            @Parameter(description = "Process card ID") @PathVariable Long id,
            @Valid @RequestBody ProcessCardDTO processCardDTO) {
        ProcessCardDTO updated = processCardService.updateProcessCard(id, processCardDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a process card", description = "Deletes a process card and all its nested entities")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Process card deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Process card not found")
    })
    public ResponseEntity<Void> deleteProcessCard(
            @Parameter(description = "Process card ID") @PathVariable Long id) {
        processCardService.deleteProcessCard(id);
        return ResponseEntity.noContent().build();
    }
}
