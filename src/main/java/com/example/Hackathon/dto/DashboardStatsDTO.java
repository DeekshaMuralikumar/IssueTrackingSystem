package com.example.Hackathon.dto;


import java.util.Map;

import lombok.Data;

@Data
public class DashboardStatsDTO {
    private Long totalIssues;
    private Long openIssues;
    private Long inProgressIssues;
    private Long resolvedIssues;
    private Long closedIssues;
    private Long myAssignedIssues;
    private Long myCreatedIssues;
    private Map<String, Long> priorityDistribution;
    private Map<String, Long> statusDistribution;
}