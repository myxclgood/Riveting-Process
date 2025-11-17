package com.processcard.approval.config;

import com.processcard.approval.model.ApprovalStage;
import com.processcard.approval.model.ApprovalStageType;
import com.processcard.approval.model.ApprovalWorkflow;
import com.processcard.approval.repository.ApprovalWorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ApprovalWorkflowRepository workflowRepository;

    @Override
    public void run(String... args) {
        if (workflowRepository.count() == 0) {
            createDefaultWorkflow();
            log.info("Default approval workflow initialized");
        }
    }

    private void createDefaultWorkflow() {
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .name("Standard Three-Stage Approval")
                .description("Standard approval workflow with Process Engineer, Quality Lead, and Production Manager stages")
                .active(true)
                .build();

        ApprovalStage stage1 = ApprovalStage.builder()
                .name("Process Engineer Review")
                .stageType(ApprovalStageType.PROCESS_ENGINEER)
                .stageOrder(1)
                .required(true)
                .description("Initial review by process engineering team")
                .build();

        ApprovalStage stage2 = ApprovalStage.builder()
                .name("Quality Lead Review")
                .stageType(ApprovalStageType.QUALITY_LEAD)
                .stageOrder(2)
                .required(true)
                .description("Quality assurance review")
                .build();

        ApprovalStage stage3 = ApprovalStage.builder()
                .name("Production Manager Approval")
                .stageType(ApprovalStageType.PRODUCTION_MANAGER)
                .stageOrder(3)
                .required(true)
                .description("Final approval by production management")
                .build();

        workflow.addStage(stage1);
        workflow.addStage(stage2);
        workflow.addStage(stage3);

        workflowRepository.save(workflow);
    }
}
