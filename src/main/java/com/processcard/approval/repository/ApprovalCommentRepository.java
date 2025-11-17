package com.processcard.approval.repository;

import com.processcard.approval.model.ApprovalComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalCommentRepository extends JpaRepository<ApprovalComment, Long> {
}
