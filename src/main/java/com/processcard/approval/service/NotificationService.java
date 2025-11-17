package com.processcard.approval.service;

import com.processcard.approval.model.ApprovalTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void notifyTaskCreated(ApprovalTask task) {
        log.info("Notification: New approval task created - Task ID: {}, Assigned Role: {}, Process Card: {}", 
                task.getId(), task.getAssignedRole(), task.getProcessCard().getTitle());
    }

    public void notifyTaskApproved(ApprovalTask task, String approver) {
        log.info("Notification: Task approved - Task ID: {}, Approver: {}, Process Card: {}", 
                task.getId(), approver, task.getProcessCard().getTitle());
    }

    public void notifyTaskRejected(ApprovalTask task, String rejector) {
        log.info("Notification: Task rejected - Task ID: {}, Rejector: {}, Process Card: {}", 
                task.getId(), rejector, task.getProcessCard().getTitle());
    }

    public void notifyTaskEscalated(ApprovalTask task) {
        log.info("Notification: Task escalated - Task ID: {}, Assigned Role: {}, Process Card: {}", 
                task.getId(), task.getAssignedRole(), task.getProcessCard().getTitle());
    }

    public void notifyWorkflowCompleted(Long processCardId, String title) {
        log.info("Notification: Workflow completed for Process Card ID: {}, Title: {}", 
                processCardId, title);
    }
}
