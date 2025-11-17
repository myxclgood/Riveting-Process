package com.processcard.approval.repository;

import com.processcard.approval.model.ApprovalWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, Long> {
    List<ApprovalWorkflow> findByActive(boolean active);
    Optional<ApprovalWorkflow> findFirstByActiveOrderByCreatedAtDesc(boolean active);
}
