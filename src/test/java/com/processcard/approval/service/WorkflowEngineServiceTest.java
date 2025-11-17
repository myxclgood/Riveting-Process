package com.processcard.approval.service;

import com.processcard.approval.exception.InvalidWorkflowStateException;
import com.processcard.approval.exception.ResourceNotFoundException;
import com.processcard.approval.model.*;
import com.processcard.approval.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WorkflowEngineServiceTest {

    @Autowired
    private WorkflowEngineService workflowEngineService;

    @Autowired
    private ProcessCardRepository processCardRepository;

    @Autowired
    private ApprovalWorkflowRepository workflowRepository;

    @Autowired
    private ApprovalTaskRepository taskRepository;

    private ProcessCard processCard;
    private ApprovalWorkflow workflow;

    @BeforeEach
    void setUp() {
        processCard = ProcessCard.builder()
                .title("Test Process Card")
                .description("Test Description")
                .content("Test Content")
                .createdBy("testuser")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        processCard = processCardRepository.save(processCard);

        workflow = ApprovalWorkflow.builder()
                .name("Test Workflow")
                .description("Test Description")
                .active(true)
                .build();

        ApprovalStage stage1 = ApprovalStage.builder()
                .name("Engineer Review")
                .stageType(ApprovalStageType.PROCESS_ENGINEER)
                .stageOrder(1)
                .required(true)
                .build();

        ApprovalStage stage2 = ApprovalStage.builder()
                .name("Quality Review")
                .stageType(ApprovalStageType.QUALITY_LEAD)
                .stageOrder(2)
                .required(true)
                .build();

        ApprovalStage stage3 = ApprovalStage.builder()
                .name("Manager Approval")
                .stageType(ApprovalStageType.PRODUCTION_MANAGER)
                .stageOrder(3)
                .required(true)
                .build();

        workflow.addStage(stage1);
        workflow.addStage(stage2);
        workflow.addStage(stage3);
        workflow = workflowRepository.save(workflow);
    }

    @Test
    void testSubmitForApproval_Success() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        ProcessCard updated = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.IN_REVIEW, updated.getStatus());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(updated);
        assertEquals(3, tasks.size());
        assertTrue(tasks.stream().allMatch(task -> task.getStatus() == ApprovalTaskStatus.PENDING));
    }

    @Test
    void testSubmitForApproval_NotInDraftStatus() {
        processCard.setStatus(ProcessCardStatus.APPROVED);
        processCardRepository.save(processCard);

        assertThrows(InvalidWorkflowStateException.class, 
            () -> workflowEngineService.submitForApproval(processCard.getId(), workflow.getId()));
    }

    @Test
    void testSubmitForApproval_WorkflowNotFound() {
        assertThrows(ResourceNotFoundException.class, 
            () -> workflowEngineService.submitForApproval(processCard.getId(), 999L));
    }

    @Test
    void testApproveTask_Success() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        ApprovalTask firstTask = tasks.get(0);

        workflowEngineService.approveTask(firstTask.getId(), "approver", "Looks good");

        ApprovalTask updated = taskRepository.findById(firstTask.getId()).orElseThrow();
        assertEquals(ApprovalTaskStatus.APPROVED, updated.getStatus());
        assertEquals("approver", updated.getCompletedBy());
        assertNotNull(updated.getCompletedAt());
        assertEquals(1, updated.getComments().size());
    }

    @Test
    void testRejectTask_Success() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        ApprovalTask firstTask = tasks.get(0);

        workflowEngineService.rejectTask(firstTask.getId(), "rejector", "Needs changes");

        ApprovalTask updated = taskRepository.findById(firstTask.getId()).orElseThrow();
        assertEquals(ApprovalTaskStatus.REJECTED, updated.getStatus());

        ProcessCard updatedCard = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.REJECTED, updatedCard.getStatus());
        assertFalse(updatedCard.isPublishable());
    }

    @Test
    void testWorkflowCompletion_AllApproved() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        for (ApprovalTask task : tasks) {
            workflowEngineService.approveTask(task.getId(), "approver", "Approved");
        }

        ProcessCard completed = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.APPROVED, completed.getStatus());
        assertTrue(completed.isPublishable());
        assertNotNull(completed.getDocumentPath());
    }

    @Test
    void testGetPendingTasksByRole() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> engineerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PROCESS_ENGINEER");
        assertEquals(1, engineerTasks.size());

        List<ApprovalTask> qualityTasks = workflowEngineService.getPendingTasksByRole("ROLE_QUALITY_LEAD");
        assertEquals(1, qualityTasks.size());

        List<ApprovalTask> managerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PRODUCTION_MANAGER");
        assertEquals(1, managerTasks.size());
    }

    @Test
    void testApproveTask_AlreadyCompleted() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        ApprovalTask firstTask = tasks.get(0);

        workflowEngineService.approveTask(firstTask.getId(), "approver", "Approved");

        assertThrows(InvalidWorkflowStateException.class, 
            () -> workflowEngineService.approveTask(firstTask.getId(), "approver2", "Approved again"));
    }
}
