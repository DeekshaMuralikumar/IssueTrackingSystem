package com.example.Hackathon.dto;


import java.time.LocalDateTime;

import com.example.Hackathon.entity.IssuePriority;
import com.example.Hackathon.entity.IssueStatus;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IssueDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    private IssueStatus status;
    private IssuePriority priority;
    private Long createdById;
    private Long assignedToId;
    private LocalDateTime dueDate;
    private String resolutionDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For assignment
    private String assignedToName;
    private String createdByName;
}