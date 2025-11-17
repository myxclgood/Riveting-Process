package com.processcard.approval.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.processcard.approval.dto.ProcessCardRequest;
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
class ProcessCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProcessCardRepository processCardRepository;

    @Autowired
    private ApprovalWorkflowRepository workflowRepository;

    private ApprovalWorkflow workflow;

    @BeforeEach
    void setUp() {
        workflow = ApprovalWorkflow.builder()
                .name("Test Workflow")
                .description("Test")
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
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testCreateProcessCard() throws Exception {
        ProcessCardRequest request = ProcessCardRequest.builder()
                .title("New Process Card")
                .description("Description")
                .content("Content")
                .build();

        mockMvc.perform(post("/api/process-cards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("New Process Card")))
                .andExpect(jsonPath("$.status", is("DRAFT")))
                .andExpect(jsonPath("$.createdBy", is("engineer")));
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testGetProcessCard() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        card = processCardRepository.save(card);

        mockMvc.perform(get("/api/process-cards/{id}", card.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Test Card")))
                .andExpect(jsonPath("$.status", is("DRAFT")));
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testUpdateProcessCard() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Old Title")
                .description("Old Description")
                .content("Old Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        card = processCardRepository.save(card);

        ProcessCardRequest request = ProcessCardRequest.builder()
                .title("New Title")
                .description("New Description")
                .content("New Content")
                .build();

        mockMvc.perform(put("/api/process-cards/{id}", card.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New Title")))
                .andExpect(jsonPath("$.description", is("New Description")));
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testSubmitForApproval() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        card = processCardRepository.save(card);

        mockMvc.perform(post("/api/process-cards/{id}/submit", card.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isOk());

        ProcessCard updated = processCardRepository.findById(card.getId()).orElseThrow();
        assert updated.getStatus() == ProcessCardStatus.IN_REVIEW;
    }

    @Test
    @WithMockUser(username = "quality", roles = "QUALITY_LEAD")
    void testSubmitForApproval_WrongRole() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();
        card = processCardRepository.save(card);

        mockMvc.perform(post("/api/process-cards/{id}/submit", card.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager", roles = "PRODUCTION_MANAGER")
    void testPublishProcessCard() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.APPROVED)
                .version(1)
                .publishable(true)
                .build();
        card = processCardRepository.save(card);

        mockMvc.perform(post("/api/process-cards/{id}/publish", card.getId()))
                .andExpect(status().isOk());

        ProcessCard updated = processCardRepository.findById(card.getId()).orElseThrow();
        assert updated.getStatus() == ProcessCardStatus.PUBLISHED;
    }

    @Test
    @WithMockUser(username = "engineer", roles = "PROCESS_ENGINEER")
    void testPublishProcessCard_WrongRole() throws Exception {
        ProcessCard card = ProcessCard.builder()
                .title("Test Card")
                .description("Test")
                .content("Content")
                .createdBy("engineer")
                .status(ProcessCardStatus.APPROVED)
                .version(1)
                .publishable(true)
                .build();
        card = processCardRepository.save(card);

        mockMvc.perform(post("/api/process-cards/{id}/publish", card.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateProcessCard_Unauthenticated() throws Exception {
        ProcessCardRequest request = ProcessCardRequest.builder()
                .title("New Process Card")
                .description("Description")
                .content("Content")
                .build();

        mockMvc.perform(post("/api/process-cards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
