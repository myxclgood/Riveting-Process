package com.processcard.approval.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessCardRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    private String content;
}
