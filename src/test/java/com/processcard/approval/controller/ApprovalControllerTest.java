package com.processcard.approval.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.processcard.approval.dto.ApprovalDecisionRequest;
import com.processcard.approval.model.*;
import com.processcard.approval.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProcessCardRepository processCardRepository;

    @Autowired
    private ApprovalWorkflowRepository workflowRepository;

    @Autowired
    private ApprovalTaskRepository taskRepository;

    private ProcessCard processCard;
    private ApprovalWorkflow workflow;
    private ApprovalTask task;

    @BeforeEach
    void setUp() {
        processCard = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.IN_REVIEW)
                .version(1)
                .publishable(false)
                .build();
        processCard = processCardRepository.save(processCard);

        workflow = ApprovalWorkflow.builder()
                .name("Test Workflow")
                .description("Test")
                .active(true)
                .build();

        ApprovalStage stage = ApprovalStage.builder()
                .name("Engineer Review")
                .stageType(ApprovalStageType.PROCESS_ENGINEER)
                .stageOrder(1)
                .required(true)
                .build();

        workflow.addStage(stage);
        workflow = workflowRepository.save(workflow);

        task = ApprovalTask.builder()
                .processCard(processCard)
                .stage(stage)
                .status(ApprovalTaskStatus.PENDING)
                .assignedRole("ROLE_PROCESS_ENGINEER")
                .build();
        task = taskRepository.save(task);
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testGetPendingApprovals() throws Exception {
        mockMvc.perform(get("/api/approvals/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].processCardTitle", is("Test Card")))
                .andExpect(jsonPath("$[0].status", is("PENDING")));
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testApproveTask() throws Exception {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
                .approved(true)
                .comment("Approved successfully")
                .build();

        mockMvc.perform(post("/api/approvals/{taskId}/approve", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        ApprovalTask updated = taskRepository.findById(task.getId()).orElseThrow();
        assert updated.getStatus() == ApprovalTaskStatus.APPROVED;
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testRejectTask() throws Exception {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
                .approved(false)
                .comment("Needs improvements")
                .build();

        mockMvc.perform(post("/api/approvals/{taskId}/reject", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        ApprovalTask updated = taskRepository.findById(task.getId()).orElseThrow();
        assert updated.getStatus() == ApprovalTaskStatus.REJECTED;

        ProcessCard updatedCard = processCardRepository.findById(processCard.getId()).orElseThrow();
        assert updatedCard.getStatus() == ProcessCardStatus.REJECTED;
    }

    @Test
    @WithMockUser(username = "quality", roles = "QUALITY_LEAD")
    void testApproveTask_WrongRole() throws Exception {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
                .approved(true)
                .comment("Approved")
                .build();

        mockMvc.perform(post("/api/approvals/{taskId}/approve", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testApproveTask_Unauthenticated() throws Exception {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
                .approved(true)
                .comment("Approved")
                .build();

        mockMvc.perform(post("/api/approvals/{taskId}/approve", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "manager", roles = "PRODUCTION_MANAGER")
    void testGetPendingApprovalsByRole() throws Exception {
        mockMvc.perform(get("/api/approvals/pending/PROCESS_ENGINEER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testGetPendingApprovalsByRole_NotManager() throws Exception {
        mockMvc.perform(get("/api/approvals/pending/QUALITY_LEAD"))
                .andExpect(status().isForbidden());
    }
}
