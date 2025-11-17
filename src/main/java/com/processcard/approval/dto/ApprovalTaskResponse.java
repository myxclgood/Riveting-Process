package com.processcard.approval.dto;

import com.processcard.approval.model.ApprovalTaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalTaskResponse {
    private Long id;
    private Long processCardId;
    private String processCardTitle;
    private String stageName;
    private String stageType;
    private ApprovalTaskStatus status;
    private String assignedRole;
    private String assignedTo;
    private String completedBy;
    private LocalDateTime createdAt;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private boolean escalated;
    private LocalDateTime escalatedAt;
    private List<CommentResponse> comments;
}
