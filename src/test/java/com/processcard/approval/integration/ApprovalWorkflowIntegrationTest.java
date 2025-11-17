package com.processcard.approval.integration;

import com.processcard.approval.model.*;
import com.processcard.approval.repository.*;
import com.processcard.approval.service.WorkflowEngineService;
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
class ApprovalWorkflowIntegrationTest {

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
                .title("Integration Test Process Card")
                .description("Full workflow test")
                .content("Content for testing")
                .createdBy("engineer")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        processCard = processCardRepository.save(processCard);

        workflow = ApprovalWorkflow.builder()
                .name("Complete Test Workflow")
                .description("Three-stage approval")
                .active(true)
                .build();

        ApprovalStage stage1 = ApprovalStage.builder()
                .name("Process Engineer Review")
                .stageType(ApprovalStageType.PROCESS_ENGINEER)
                .stageOrder(1)
                .required(true)
                .description("Engineering review")
                .build();

        ApprovalStage stage2 = ApprovalStage.builder()
                .name("Quality Lead Review")
                .stageType(ApprovalStageType.QUALITY_LEAD)
                .stageOrder(2)
                .required(true)
                .description("Quality review")
                .build();

        ApprovalStage stage3 = ApprovalStage.builder()
                .name("Production Manager Approval")
                .stageType(ApprovalStageType.PRODUCTION_MANAGER)
                .stageOrder(3)
                .required(true)
                .description("Final approval")
                .build();

        workflow.addStage(stage1);
        workflow.addStage(stage2);
        workflow.addStage(stage3);
        workflow = workflowRepository.save(workflow);
    }

    @Test
    void testCompleteApprovalWorkflow_AllStagesApproved() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        ProcessCard submitted = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.IN_REVIEW, submitted.getStatus());

        List<ApprovalTask> engineerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PROCESS_ENGINEER");
        assertEquals(1, engineerTasks.size());
        ApprovalTask engineerTask = engineerTasks.get(0);
        workflowEngineService.approveTask(engineerTask.getId(), "engineer", "Engineering approved");

        List<ApprovalTask> qualityTasks = workflowEngineService.getPendingTasksByRole("ROLE_QUALITY_LEAD");
        assertEquals(1, qualityTasks.size());
        ApprovalTask qualityTask = qualityTasks.get(0);
        workflowEngineService.approveTask(qualityTask.getId(), "quality", "Quality approved");

        List<ApprovalTask> managerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PRODUCTION_MANAGER");
        assertEquals(1, managerTasks.size());
        ApprovalTask managerTask = managerTasks.get(0);
        workflowEngineService.approveTask(managerTask.getId(), "manager", "Management approved");

        ProcessCard completed = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.APPROVED, completed.getStatus());
        assertTrue(completed.isPublishable());
        assertNotNull(completed.getDocumentPath());

        List<ApprovalTask> allTasks = taskRepository.findByProcessCard(completed);
        assertEquals(3, allTasks.size());
        assertTrue(allTasks.stream().allMatch(task -> task.getStatus() == ApprovalTaskStatus.APPROVED));
    }

    @Test
    void testRejectionWorkflow_FirstStageRejects() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> engineerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PROCESS_ENGINEER");
        ApprovalTask engineerTask = engineerTasks.get(0);
        workflowEngineService.rejectTask(engineerTask.getId(), "engineer", "Needs major revisions");

        ProcessCard rejected = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.REJECTED, rejected.getStatus());
        assertFalse(rejected.isPublishable());

        ApprovalTask rejectedTask = taskRepository.findById(engineerTask.getId()).orElseThrow();
        assertEquals(ApprovalTaskStatus.REJECTED, rejectedTask.getStatus());
        assertEquals("engineer", rejectedTask.getCompletedBy());
        assertFalse(rejectedTask.getComments().isEmpty());
    }

    @Test
    void testRejectionWorkflow_MiddleStageRejects() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> engineerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PROCESS_ENGINEER");
        ApprovalTask engineerTask = engineerTasks.get(0);
        workflowEngineService.approveTask(engineerTask.getId(), "engineer", "Engineering looks good");

        List<ApprovalTask> qualityTasks = workflowEngineService.getPendingTasksByRole("ROLE_QUALITY_LEAD");
        ApprovalTask qualityTask = qualityTasks.get(0);
        workflowEngineService.rejectTask(qualityTask.getId(), "quality", "Quality issues found");

        ProcessCard rejected = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(ProcessCardStatus.REJECTED, rejected.getStatus());
        assertFalse(rejected.isPublishable());

        List<ApprovalTask> allTasks = taskRepository.findByProcessCard(rejected);
        long pendingCount = allTasks.stream()
                .filter(task -> task.getStatus() == ApprovalTaskStatus.PENDING)
                .count();
        assertEquals(0, pendingCount);
    }

    @Test
    void testRoleBasedTaskFiltering() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> engineerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PROCESS_ENGINEER");
        assertEquals(1, engineerTasks.size());
        assertEquals(ApprovalStageType.PROCESS_ENGINEER, engineerTasks.get(0).getStage().getStageType());

        List<ApprovalTask> qualityTasks = workflowEngineService.getPendingTasksByRole("ROLE_QUALITY_LEAD");
        assertEquals(1, qualityTasks.size());
        assertEquals(ApprovalStageType.QUALITY_LEAD, qualityTasks.get(0).getStage().getStageType());

        List<ApprovalTask> managerTasks = workflowEngineService.getPendingTasksByRole("ROLE_PRODUCTION_MANAGER");
        assertEquals(1, managerTasks.size());
        assertEquals(ApprovalStageType.PRODUCTION_MANAGER, managerTasks.get(0).getStage().getStageType());
    }

    @Test
    void testWorkflowVersionControl() {
        workflowEngineService.submitForApproval(processCard.getId(), workflow.getId());

        List<ApprovalTask> tasks = taskRepository.findByProcessCard(processCard);
        for (ApprovalTask task : tasks) {
            workflowEngineService.approveTask(task.getId(), "approver", "Approved");
        }

        ProcessCard approved = processCardRepository.findById(processCard.getId()).orElseThrow();
        assertEquals(1, approved.getVersion());
        assertTrue(approved.isPublishable());
        assertEquals(ProcessCardStatus.APPROVED, approved.getStatus());
    }
}
