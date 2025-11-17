package com.processcard.approval.service;

import com.processcard.approval.model.ApprovalTask;
import com.processcard.approval.model.ApprovalTaskStatus;
import com.processcard.approval.repository.ApprovalTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EscalationService {

    private final ApprovalTaskRepository taskRepository;
    private final NotificationService notificationService;

    @Transactional
    public void escalateTask(ApprovalTask task) {
        if (task.getStatus() == ApprovalTaskStatus.PENDING && !task.isEscalated()) {
            task.setEscalated(true);
            task.setEscalatedAt(LocalDateTime.now());
            task.setStatus(ApprovalTaskStatus.ESCALATED);
            taskRepository.save(task);
            
            notificationService.notifyTaskEscalated(task);
            
            log.info("Task escalated - Task ID: {}, Process Card: {}", 
                    task.getId(), task.getProcessCard().getTitle());
        }
    }

    public void checkAndEscalateOverdueTasks() {
        log.info("Checking for overdue tasks to escalate (placeholder implementation)");
    }
}
