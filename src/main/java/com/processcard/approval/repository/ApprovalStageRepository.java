package com.processcard.approval.repository;

import com.processcard.approval.model.ApprovalStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Long> {
}
