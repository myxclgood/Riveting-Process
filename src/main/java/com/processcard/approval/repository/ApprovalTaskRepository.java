package com.processcard.approval.repository;

import com.processcard.approval.model.ApprovalTask;
import com.processcard.approval.model.ApprovalTaskStatus;
import com.processcard.approval.model.ProcessCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalTaskRepository extends JpaRepository<ApprovalTask, Long> {
    List<ApprovalTask> findByProcessCard(ProcessCard processCard);
    List<ApprovalTask> findByProcessCardAndStatus(ProcessCard processCard, ApprovalTaskStatus status);
    List<ApprovalTask> findByAssignedRoleAndStatus(String assignedRole, ApprovalTaskStatus status);
    
    @Query("SELECT t FROM ApprovalTask t WHERE t.assignedRole = :role AND t.status = :status ORDER BY t.createdAt ASC")
    List<ApprovalTask> findPendingTasksByRole(@Param("role") String role, @Param("status") ApprovalTaskStatus status);
    
    @Query("SELECT COUNT(t) FROM ApprovalTask t WHERE t.processCard = :processCard AND t.status = :status")
    long countByProcessCardAndStatus(@Param("processCard") ProcessCard processCard, @Param("status") ApprovalTaskStatus status);
}
