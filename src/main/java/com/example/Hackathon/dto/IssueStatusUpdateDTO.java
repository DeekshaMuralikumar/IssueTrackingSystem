package com.example.Hackathon.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IssueStatusUpdateDTO {
    @NotBlank(message = "Change reason is required")
    private String changeReason;
}