package com.example.Hackathon.services;


import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Hackathon.dto.IssueDTO;
import com.example.Hackathon.dto.IssueStatusUpdateDTO;
import com.example.Hackathon.entity.Issue;
import com.example.Hackathon.entity.IssueHistory;
import com.example.Hackathon.entity.IssueStatus;
import com.example.Hackathon.entity.User;
import com.example.Hackathon.entity.UserRole;
import com.example.Hackathon.exception.BusinessException;
import com.example.Hackathon.exception.ResourceNotFoundException;
import com.example.Hackathon.repository.IssueHistoryRepository;
import com.example.Hackathon.repository.IssueRepository;
// import java.util.stream.Collectors;

@Service
public class IssueService {
    
    @Autowired
    private IssueRepository issueRepository;
    
    @Autowired
    private IssueHistoryRepository issueHistoryRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public IssueDTO createIssue(IssueDTO issueDTO) {
        User currentUser = userService.getCurrentUser();
        
        // Only TESTER can create issues
        if (currentUser.getRole() != UserRole.TESTER) {
            throw new BusinessException("Only TESTER can create issues");
        }
        
        Issue issue = modelMapper.map(issueDTO, Issue.class);
        issue.setCreatedBy(currentUser);
        issue.setStatus(IssueStatus.OPEN);
        
        Issue savedIssue = issueRepository.save(issue);
        logStatusChange(savedIssue, null, IssueStatus.OPEN, "Issue created");
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO assignIssue(Long issueId, Long userId) {
        Issue issue = getIssueById(issueId);
        User assignedUser = userService.getUserById(userId);
        
        // Only DEVELOPER can be assigned
        if (assignedUser.getRole() != UserRole.DEVELOPER) {
            throw new BusinessException("Only DEVELOPER can be assigned issues");
        }
        
        issue.setAssignedTo(assignedUser);
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, savedIssue.getStatus(), savedIssue.getStatus(), 
                       "Assigned to " + assignedUser.getFullName());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO startProgress(Long issueId, IssueStatusUpdateDTO dto) {
        Issue issue = getIssueById(issueId);
        User currentUser = userService.getCurrentUser();
        
        // Check if current user is assigned to this issue
        if (!issue.getAssignedTo().getId().equals(currentUser.getId())) {
            throw new BusinessException("Only assigned developer can start progress");
        }
        
        // Validate status transition
        validateStatusTransition(issue.getStatus(), IssueStatus.IN_PROGRESS);
        
        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(IssueStatus.IN_PROGRESS);
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, oldStatus, IssueStatus.IN_PROGRESS, dto.getChangeReason());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO resolveIssue(Long issueId, IssueStatusUpdateDTO dto) {
        Issue issue = getIssueById(issueId);
        User currentUser = userService.getCurrentUser();
        
        // Check if current user is assigned to this issue
        if (!issue.getAssignedTo().getId().equals(currentUser.getId())) {
            throw new BusinessException("Only assigned developer can resolve issue");
        }
        
        // Validate status transition
        validateStatusTransition(issue.getStatus(), IssueStatus.RESOLVED);
        
        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(IssueStatus.RESOLVED);
        issue.setResolutionDetails(dto.getChangeReason());
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, oldStatus, IssueStatus.RESOLVED, dto.getChangeReason());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO closeIssue(Long issueId, IssueStatusUpdateDTO dto) {
        Issue issue = getIssueById(issueId);
        User currentUser = userService.getCurrentUser();
        
        // Only TESTER can close issues
        if (currentUser.getRole() != UserRole.TESTER) {
            throw new BusinessException("Only TESTER can close issues");
        }
        
        // Validate status transition
        validateStatusTransition(issue.getStatus(), IssueStatus.CLOSED);
        
        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(IssueStatus.CLOSED);
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, oldStatus, IssueStatus.CLOSED, dto.getChangeReason());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO rejectIssue(Long issueId, IssueStatusUpdateDTO dto) {
        Issue issue = getIssueById(issueId);
        User currentUser = userService.getCurrentUser();
        
        // Only TESTER can reject issues
        if (currentUser.getRole() != UserRole.TESTER) {
            throw new BusinessException("Only TESTER can reject issues");
        }
        
        // Validate status transition (only from RESOLVED to REOPENED)
        if (issue.getStatus() != IssueStatus.RESOLVED) {
            throw new BusinessException("Only RESOLVED issues can be rejected");
        }
        
        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(IssueStatus.REOPENED);
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, oldStatus, IssueStatus.REOPENED, dto.getChangeReason());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    @Transactional
    public IssueDTO cancelIssue(Long issueId, IssueStatusUpdateDTO dto) {
        Issue issue = getIssueById(issueId);
        User currentUser = userService.getCurrentUser();
        
        // Only TESTER can cancel issues
        if (currentUser.getRole() != UserRole.TESTER) {
            throw new BusinessException("Only TESTER can cancel issues");
        }
        
        // Only OPEN issues can be cancelled
        if (issue.getStatus() != IssueStatus.OPEN) {
            throw new BusinessException("Only OPEN issues can be cancelled");
        }
        
        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(IssueStatus.CLOSED); // Cancelled issues go to CLOSED
        Issue savedIssue = issueRepository.save(issue);
        
        logStatusChange(savedIssue, oldStatus, IssueStatus.CLOSED, 
                       "Cancelled: " + dto.getChangeReason());
        
        return modelMapper.map(savedIssue, IssueDTO.class);
    }
    
    public Page<IssueDTO> getCompletedIssues(Pageable pageable) {
        List<IssueStatus> completedStatuses = List.of(IssueStatus.CLOSED);
        Page<Issue> issues = issueRepository.findByStatusIn(completedStatuses, pageable);
        
        return issues.map(issue -> {
            IssueDTO dto = modelMapper.map(issue, IssueDTO.class);
            dto.setAssignedToName(issue.getAssignedTo() != null ? 
                                  issue.getAssignedTo().getFullName() : null);
            dto.setCreatedByName(issue.getCreatedBy().getFullName());
            return dto;
        });
    }
    
    public Page<IssueDTO> getMyAssignedIssues(User user, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByAssignedTo(user, pageable);
        return issues.map(issue -> modelMapper.map(issue, IssueDTO.class));
    }
    
    public Page<IssueDTO> getMyCreatedIssues(User user, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByCreatedBy(user, pageable);
        return issues.map(issue -> modelMapper.map(issue, IssueDTO.class));
    }
    
    public Issue getIssueById(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
    }
    
    private void validateStatusTransition(IssueStatus from, IssueStatus to) {
        // Define valid transitions
        switch (from) {
            case OPEN -> {
                if (to != IssueStatus.IN_PROGRESS) {
                    throw new BusinessException("OPEN can only transition to IN_PROGRESS");
                }
            }
            case IN_PROGRESS -> {
                if (to != IssueStatus.RESOLVED) {
                    throw new BusinessException("IN_PROGRESS can only transition to RESOLVED");
                }
            }
            case RESOLVED -> {
                if (to != IssueStatus.CLOSED && to != IssueStatus.REOPENED) {
                    throw new BusinessException("RESOLVED can only transition to CLOSED or REOPENED");
                }
            }
            case REOPENED -> {
                if (to != IssueStatus.IN_PROGRESS) {
                    throw new BusinessException("REOPENED can only transition to IN_PROGRESS");
                }
            }
            case CLOSED -> throw new BusinessException("CLOSED issues cannot be modified");
            default -> throw new BusinessException("Invalid status transition");
        }
    }
    
    private void logStatusChange(Issue issue, IssueStatus fromStatus, IssueStatus toStatus, String reason) {
        IssueHistory history = new IssueHistory();
        history.setIssue(issue);
        history.setChangedBy(userService.getCurrentUser());
        history.setFromStatus(fromStatus);
        history.setToStatus(toStatus);
        history.setChangeReason(reason);
        history.setChangedAt(LocalDateTime.now());
        
        issueHistoryRepository.save(history);
    }
}
