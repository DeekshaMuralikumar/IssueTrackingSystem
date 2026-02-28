package com.example.Hackathon.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Hackathon.dto.IssueDTO;
import com.example.Hackathon.dto.IssueStatusUpdateDTO;
import com.example.Hackathon.services.IssueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/issues")
public class IssueController {
    
    @Autowired
    private IssueService issueService;
    
    @PostMapping
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<IssueDTO> createIssue(@Valid @RequestBody IssueDTO issueDTO) {
        IssueDTO createdIssue = issueService.createIssue(issueDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdIssue);
    }
    
    @PutMapping("/{id}/assign/{userId}")
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<IssueDTO> assignIssue(
            @PathVariable Long id, 
            @PathVariable Long userId) {
        IssueDTO updatedIssue = issueService.assignIssue(id, userId);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @PutMapping("/{id}/start")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<IssueDTO> startProgress(
            @PathVariable Long id,
            @Valid @RequestBody IssueStatusUpdateDTO dto) {
        IssueDTO updatedIssue = issueService.startProgress(id, dto);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<IssueDTO> resolveIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueStatusUpdateDTO dto) {
        IssueDTO updatedIssue = issueService.resolveIssue(id, dto);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<IssueDTO> closeIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueStatusUpdateDTO dto) {
        IssueDTO updatedIssue = issueService.closeIssue(id, dto);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<IssueDTO> rejectIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueStatusUpdateDTO dto) {
        IssueDTO updatedIssue = issueService.rejectIssue(id, dto);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<IssueDTO> cancelIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueStatusUpdateDTO dto) {
        IssueDTO updatedIssue = issueService.cancelIssue(id, dto);
        return ResponseEntity.ok(updatedIssue);
    }
    
    @GetMapping("/completed")
    public ResponseEntity<Page<IssueDTO>> getCompletedIssues(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) 
            Pageable pageable) {
        Page<IssueDTO> issues = issueService.getCompletedIssues(pageable);
        return ResponseEntity.ok(issues);
    }
}
