package com.processcard.approval.controller;

import com.processcard.approval.dto.ProcessCardRequest;
import com.processcard.approval.dto.ProcessCardResponse;
import com.processcard.approval.dto.SubmitForApprovalRequest;
import com.processcard.approval.service.ProcessCardService;
import com.processcard.approval.service.WorkflowEngineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/process-cards")
@RequiredArgsConstructor
public class ProcessCardController {

    private final ProcessCardService processCardService;
    private final WorkflowEngineService workflowEngineService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<ProcessCardResponse> createProcessCard(
            @Valid @RequestBody ProcessCardRequest request,
            Authentication authentication) {
        ProcessCardResponse response = processCardService.createProcessCard(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<ProcessCardResponse> getProcessCard(@PathVariable Long id) {
        ProcessCardResponse response = processCardService.getProcessCard(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<List<ProcessCardResponse>> getAllProcessCards() {
        List<ProcessCardResponse> responses = processCardService.getAllProcessCards();
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<ProcessCardResponse> updateProcessCard(
            @PathVariable Long id,
            @Valid @RequestBody ProcessCardRequest request,
            Authentication authentication) {
        ProcessCardResponse response = processCardService.updateProcessCard(id, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('PROCESS_ENGINEER')")
    public ResponseEntity<Void> submitForApproval(
            @PathVariable Long id,
            @RequestBody(required = false) SubmitForApprovalRequest request) {
        Long workflowId = request != null ? request.getWorkflowId() : null;
        workflowEngineService.submitForApproval(id, workflowId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('PRODUCTION_MANAGER')")
    public ResponseEntity<Void> publishProcessCard(@PathVariable Long id) {
        processCardService.publishProcessCard(id);
        return ResponseEntity.ok().build();
    }
}
