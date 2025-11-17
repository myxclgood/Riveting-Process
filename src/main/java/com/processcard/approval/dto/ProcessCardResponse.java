package com.processcard.approval.dto;

import com.processcard.approval.model.ProcessCardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessCardResponse {
    private Long id;
    private String title;
    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ProcessCardStatus status;
    private Integer version;
    private String content;
    private String documentPath;
    private boolean publishable;
}
