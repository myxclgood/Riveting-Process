package com.processcard.approval.service;

import com.processcard.approval.dto.ProcessCardRequest;
import com.processcard.approval.dto.ProcessCardResponse;
import com.processcard.approval.exception.InvalidWorkflowStateException;
import com.processcard.approval.exception.ResourceNotFoundException;
import com.processcard.approval.model.ProcessCard;
import com.processcard.approval.model.ProcessCardStatus;
import com.processcard.approval.repository.ProcessCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProcessCardService {

    private final ProcessCardRepository processCardRepository;
    private final VersionControlService versionControlService;

    @Transactional
    public ProcessCardResponse createProcessCard(ProcessCardRequest request, String username) {
        ProcessCard processCard = ProcessCard.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .content(request.getContent())
                .createdBy(username)
                .status(ProcessCardStatus.DRAFT)
                .version(1)
                .publishable(false)
                .build();

        processCard = processCardRepository.save(processCard);
        return mapToResponse(processCard);
    }

    @Transactional(readOnly = true)
    public ProcessCardResponse getProcessCard(Long id) {
        ProcessCard processCard = processCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Process card not found with id: " + id));
        return mapToResponse(processCard);
    }

    @Transactional(readOnly = true)
    public List<ProcessCardResponse> getAllProcessCards() {
        return processCardRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProcessCardResponse updateProcessCard(Long id, ProcessCardRequest request, String username) {
        ProcessCard processCard = processCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Process card not found with id: " + id));

        if (processCard.getStatus() != ProcessCardStatus.DRAFT && processCard.getStatus() != ProcessCardStatus.REJECTED) {
            throw new InvalidWorkflowStateException("Can only update process cards in DRAFT or REJECTED status");
        }

        processCard.setTitle(request.getTitle());
        processCard.setDescription(request.getDescription());
        processCard.setContent(request.getContent());
        
        if (processCard.getStatus() == ProcessCardStatus.REJECTED) {
            processCard.setStatus(ProcessCardStatus.DRAFT);
        }

        processCard = processCardRepository.save(processCard);
        return mapToResponse(processCard);
    }

    @Transactional
    public void publishProcessCard(Long id) {
        ProcessCard processCard = processCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Process card not found with id: " + id));

        if (!versionControlService.canPublish(processCard)) {
            throw new InvalidWorkflowStateException("Process card has not completed all required approvals");
        }

        if (processCard.getStatus() != ProcessCardStatus.APPROVED) {
            throw new InvalidWorkflowStateException("Process card must be approved before publishing");
        }

        processCard.setStatus(ProcessCardStatus.PUBLISHED);
        processCardRepository.save(processCard);
        
        versionControlService.publish(processCard);
    }

    private ProcessCardResponse mapToResponse(ProcessCard processCard) {
        return ProcessCardResponse.builder()
                .id(processCard.getId())
                .title(processCard.getTitle())
                .description(processCard.getDescription())
                .createdBy(processCard.getCreatedBy())
                .createdAt(processCard.getCreatedAt())
                .updatedAt(processCard.getUpdatedAt())
                .status(processCard.getStatus())
                .version(processCard.getVersion())
                .content(processCard.getContent())
                .documentPath(processCard.getDocumentPath())
                .publishable(processCard.isPublishable())
                .build();
    }
}
