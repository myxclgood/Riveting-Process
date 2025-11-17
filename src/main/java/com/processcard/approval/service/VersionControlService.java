package com.processcard.approval.service;

import com.processcard.approval.model.ProcessCard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VersionControlService {

    public void createVersion(ProcessCard processCard) {
        log.info("Version control: Creating version {} for Process Card ID: {}", 
                processCard.getVersion(), processCard.getId());
    }

    public void tagApprovedVersion(ProcessCard processCard) {
        log.info("Version control: Tagging approved version {} for Process Card ID: {}", 
                processCard.getVersion(), processCard.getId());
    }

    public boolean canPublish(ProcessCard processCard) {
        boolean publishable = processCard.isPublishable();
        log.info("Version control: Checking publish eligibility for Process Card ID: {} - Result: {}", 
                processCard.getId(), publishable);
        return publishable;
    }

    public void publish(ProcessCard processCard) {
        if (canPublish(processCard)) {
            log.info("Version control: Publishing Process Card ID: {}, Version: {}", 
                    processCard.getId(), processCard.getVersion());
        } else {
            log.warn("Version control: Cannot publish Process Card ID: {} - Approvals not complete", 
                    processCard.getId());
        }
    }
}
