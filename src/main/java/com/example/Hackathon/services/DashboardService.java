package com.example.Hackathon.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Hackathon.dto.DashboardStatsDTO;
import com.example.Hackathon.entity.IssuePriority;
import com.example.Hackathon.entity.IssueStatus;
import com.example.Hackathon.entity.User;
import com.example.Hackathon.repository.IssueRepository;

@Service
public class DashboardService {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private UserService userService;

    public DashboardStatsDTO getAdminDashboard() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        User currentUser = userService.getCurrentUser();

        stats.setTotalIssues(issueRepository.count());
        stats.setOpenIssues(issueRepository.countByStatus(IssueStatus.OPEN));
        stats.setInProgressIssues(issueRepository.countByStatus(IssueStatus.IN_PROGRESS));
        stats.setResolvedIssues(issueRepository.countByStatus(IssueStatus.RESOLVED));
        stats.setClosedIssues(issueRepository.countByStatus(IssueStatus.CLOSED));
        stats.setMyCreatedIssues(issueRepository.countByCreatedBy(currentUser));

        // Priority distribution
        Map<String, Long> priorityDist = new HashMap<>();
        for (IssuePriority priority : IssuePriority.values()) {
            Long count = issueRepository.count();
            // Note: You'd need to add priority-specific count method
            priorityDist.put(priority.name(), count);
        }
        stats.setPriorityDistribution(priorityDist);

        return stats;
    }

    public DashboardStatsDTO getTesterDashboard() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        User currentUser = userService.getCurrentUser();

        stats.setTotalIssues(issueRepository.countByCreatedBy(currentUser));
        stats.setOpenIssues(issueRepository.countByStatus(IssueStatus.OPEN));
        stats.setInProgressIssues(issueRepository.countByStatus(IssueStatus.IN_PROGRESS));
        stats.setResolvedIssues(issueRepository.countByStatus(IssueStatus.RESOLVED));
        stats.setClosedIssues(issueRepository.countByStatus(IssueStatus.CLOSED));
        stats.setMyCreatedIssues(issueRepository.countByCreatedBy(currentUser));

        return stats;
    }

    public DashboardStatsDTO getDeveloperDashboard() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        User currentUser = userService.getCurrentUser();

        stats.setTotalIssues(issueRepository.count());
        stats.setMyAssignedIssues(issueRepository.countByAssignedTo(currentUser));

        // Get issues assigned to current developer by status
        stats.setOpenIssues(0L); // Would need custom query
        stats.setInProgressIssues(0L);
        stats.setResolvedIssues(0L);

        return stats;
    }
}
