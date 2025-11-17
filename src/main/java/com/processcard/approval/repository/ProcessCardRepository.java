package com.processcard.approval.repository;

import com.processcard.approval.model.ProcessCard;
import com.processcard.approval.model.ProcessCardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessCardRepository extends JpaRepository<ProcessCard, Long> {
    List<ProcessCard> findByStatus(ProcessCardStatus status);
    List<ProcessCard> findByCreatedBy(String createdBy);
}
