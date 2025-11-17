package com.processcard.approval.service;

import com.processcard.approval.exception.InvalidWorkflowStateException;
import com.processcard.approval.exception.ResourceNotFoundException;
import com.processcard.approval.model.*;
import com.processcard.approval.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkflowEngineService {

    private final ProcessCardRepository processCardRepository;
    private final ApprovalWorkflowRepository workflowRepository;
    private final ApprovalTaskRepository taskRepository;
    private final ApprovalCommentRepository commentRepository;
    private final NotificationService notificationService;
    private final VersionControlService versionControlService;
    private final DocumentGenerationService documentGenerationService;

    @Transactional
    public void submitForApproval(Long processCardId, Long workflowId) {
        ProcessCard processCard = processCardRepository.findById(processCardId)
                .orElseThrow(() -> new ResourceNotFoundException("Process card not found with id: " + processCardId));

        if (processCard.getStatus() != ProcessCardStatus.DRAFT) {
            throw new InvalidWorkflowStateException("Process card must be in DRAFT status to submit for approval");
        }

        ApprovalWorkflow workflow = workflowId != null 
                ? workflowRepository.findById(workflowId)
                        .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + workflowId))
                : workflowRepository.findFirstByActiveOrderByCreatedAtDesc(true)
                        .orElseThrow(() -> new ResourceNotFoundException("No active workflow found"));

        if (!workflow.isActive()) {
            throw new InvalidWorkflowStateException("Workflow is not active");
        }

        processCard.setStatus(ProcessCardStatus.SUBMITTED);
        processCardRepository.save(processCard);

        versionControlService.createVersion(processCard);

        createApprovalTasks(processCard, workflow);

        log.info("Process card {} submitted for approval using workflow {}", processCardId, workflow.getId());
    }

    private void createApprovalTasks(ProcessCard processCard, ApprovalWorkflow workflow) {
        for (ApprovalStage stage : workflow.getStages()) {
            ApprovalTask task = ApprovalTask.builder()
                    .processCard(processCard)
                    .stage(stage)
                    .status(ApprovalTaskStatus.PENDING)
                    .assignedRole(stage.getStageType().getRoleName())
                    .build();
            
            taskRepository.save(task);
            notificationService.notifyTaskCreated(task);
            
            log.debug("Created approval task for stage: {}, role: {}", stage.getName(), stage.getStageType().getRoleName());
        }
        
        processCard.setStatus(ProcessCardStatus.IN_REVIEW);
        processCardRepository.save(processCard);
    }

    @Transactional
    public void approveTask(Long taskId, String username, String comment) {
        ApprovalTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Approval task not found with id: " + taskId));

        if (task.getStatus() != ApprovalTaskStatus.PENDING && task.getStatus() != ApprovalTaskStatus.ESCALATED) {
            throw new InvalidWorkflowStateException("Task is not in a pending state");
        }

        task.setStatus(ApprovalTaskStatus.APPROVED);
        task.setCompletedBy(username);
        task.setCompletedAt(LocalDateTime.now());

        ApprovalComment approvalComment = ApprovalComment.builder()
                .author(username)
                .comment(comment)
                .build();
        task.addComment(approvalComment);
        commentRepository.save(approvalComment);

        taskRepository.save(task);
        notificationService.notifyTaskApproved(task, username);

        log.info("Task {} approved by {}", taskId, username);

        checkWorkflowCompletion(task.getProcessCard());
    }

    @Transactional
    public void rejectTask(Long taskId, String username, String comment) {
        ApprovalTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Approval task not found with id: " + taskId));

        if (task.getStatus() != ApprovalTaskStatus.PENDING && task.getStatus() != ApprovalTaskStatus.ESCALATED) {
            throw new InvalidWorkflowStateException("Task is not in a pending state");
        }

        task.setStatus(ApprovalTaskStatus.REJECTED);
        task.setCompletedBy(username);
        task.setCompletedAt(LocalDateTime.now());

        ApprovalComment rejectionComment = ApprovalComment.builder()
                .author(username)
                .comment(comment)
                .build();
        task.addComment(rejectionComment);
        commentRepository.save(rejectionComment);

        taskRepository.save(task);
        notificationService.notifyTaskRejected(task, username);

        ProcessCard processCard = task.getProcessCard();
        processCard.setStatus(ProcessCardStatus.REJECTED);
        processCard.setPublishable(false);
        processCardRepository.save(processCard);

        cancelPendingTasks(processCard);

        log.info("Task {} rejected by {}", taskId, username);
    }

    private void cancelPendingTasks(ProcessCard processCard) {
        List<ApprovalTask> pendingTasks = taskRepository.findByProcessCardAndStatus(
                processCard, ApprovalTaskStatus.PENDING);
        
        for (ApprovalTask task : pendingTasks) {
            task.setStatus(ApprovalTaskStatus.REJECTED);
            taskRepository.save(task);
        }
    }

    private void checkWorkflowCompletion(ProcessCard processCard) {
        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        
        boolean allApproved = tasks.stream()
                .filter(task -> task.getStage().isRequired())
                .allMatch(task -> task.getStatus() == ApprovalTaskStatus.APPROVED);
        
        boolean anyRejected = tasks.stream()
                .anyMatch(task -> task.getStatus() == ApprovalTaskStatus.REJECTED);

        if (allApproved && !anyRejected) {
            processCard.setStatus(ProcessCardStatus.APPROVED);
            processCard.setPublishable(true);
            processCardRepository.save(processCard);
            
            versionControlService.tagApprovedVersion(processCard);
            String documentPath = documentGenerationService.generateDocument(processCard);
            if (documentPath != null) {
                processCard.setDocumentPath(documentPath);
                processCardRepository.save(processCard);
            }
            
            notificationService.notifyWorkflowCompleted(processCard.getId(), processCard.getTitle());
            
            log.info("Workflow completed successfully for Process Card {}", processCard.getId());
        }
    }

    @Transactional(readOnly = true)
    public List<ApprovalTask> getPendingTasksByRole(String roleName) {
        return taskRepository.findPendingTasksByRole(roleName, ApprovalTaskStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public ApprovalTask getTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Approval task not found with id: " + taskId));
    }
}
