package com.processcard.approval.service;

import com.processcard.approval.model.ProcessCard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DocumentGenerationService {

    public String generateDocument(ProcessCard processCard) {
        if (!processCard.isPublishable()) {
            log.warn("Document generation: Cannot generate document for Process Card ID: {} - Approvals not complete", 
                    processCard.getId());
            return null;
        }
        
        String documentPath = String.format("/documents/processcard_%d_v%d.pdf", 
                processCard.getId(), processCard.getVersion());
        
        log.info("Document generation: Generating document for Process Card ID: {}, Version: {} at path: {}", 
                processCard.getId(), processCard.getVersion(), documentPath);
        
        return documentPath;
    }
}
