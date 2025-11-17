package com.processcard.approval.controller;

import com.processcard.approval.dto.ApprovalDecisionRequest;
import com.processcard.approval.dto.ApprovalTaskResponse;
import com.processcard.approval.dto.CommentResponse;
import com.processcard.approval.exception.UnauthorizedAccessException;
import com.processcard.approval.model.ApprovalTask;
import com.processcard.approval.service.WorkflowEngineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final WorkflowEngineService workflowEngineService;

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<List<ApprovalTaskResponse>> getPendingApprovals(Authentication authentication) {
        String roleName = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role.startsWith("ROLE_"))
                .findFirst()
                .orElse("ROLE_PROCESS_ENGINEER");
        
        List<ApprovalTask> tasks = workflowEngineService.getPendingTasksByRole(roleName);
        List<ApprovalTaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/pending/{role}")
    @PreAuthorize("hasRole('PRODUCTION_MANAGER')")
    public ResponseEntity<List<ApprovalTaskResponse>> getPendingApprovalsByRole(@PathVariable String role) {
        String roleName = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
        List<ApprovalTask> tasks = workflowEngineService.getPendingTasksByRole(roleName);
        List<ApprovalTaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{taskId}/approve")
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<Void> approveTask(
            @PathVariable Long taskId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            Authentication authentication) {
        
        ApprovalTask task = workflowEngineService.getTask(taskId);
        validateUserHasRole(authentication, task.getAssignedRole());
        
        workflowEngineService.approveTask(taskId, authentication.getName(), request.getComment());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{taskId}/reject")
    @PreAuthorize("hasAnyRole('PROCESS_ENGINEER', 'QUALITY_LEAD', 'PRODUCTION_MANAGER')")
    public ResponseEntity<Void> rejectTask(
            @PathVariable Long taskId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            Authentication authentication) {
        
        ApprovalTask task = workflowEngineService.getTask(taskId);
        validateUserHasRole(authentication, task.getAssignedRole());
        
        workflowEngineService.rejectTask(taskId, authentication.getName(), request.getComment());
        return ResponseEntity.ok().build();
    }

    private void validateUserHasRole(Authentication authentication, String requiredRole) {
        boolean hasRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals(requiredRole));
        
        if (!hasRole) {
            throw new UnauthorizedAccessException("User does not have the required role: " + requiredRole);
        }
    }

    private ApprovalTaskResponse mapToResponse(ApprovalTask task) {
        List<CommentResponse> comments = task.getComments() != null 
                ? task.getComments().stream()
                        .map(comment -> CommentResponse.builder()
                                .id(comment.getId())
                                .author(comment.getAuthor())
                                .comment(comment.getComment())
                                .createdAt(comment.getCreatedAt())
                                .build())
                        .collect(Collectors.toList())
                : List.of();

        return ApprovalTaskResponse.builder()
                .id(task.getId())
                .processCardId(task.getProcessCard().getId())
                .processCardTitle(task.getProcessCard().getTitle())
                .stageName(task.getStage().getName())
                .stageType(task.getStage().getStageType().name())
                .status(task.getStatus())
                .assignedRole(task.getAssignedRole())
                .assignedTo(task.getAssignedTo())
                .completedBy(task.getCompletedBy())
                .createdAt(task.getCreatedAt())
                .dueDate(task.getDueDate())
                .completedAt(task.getCompletedAt())
                .escalated(task.isEscalated())
                .escalatedAt(task.getEscalatedAt())
                .comments(comments)
                .build();
    }
}
