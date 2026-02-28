package com.example.Hackathon.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Hackathon.dto.DashboardStatsDTO;
import com.example.Hackathon.services.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DashboardStatsDTO> getAdminDashboard() {
        DashboardStatsDTO stats = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/tester")
    @PreAuthorize("hasRole('TESTER')")
    public ResponseEntity<DashboardStatsDTO> getTesterDashboard() {
        DashboardStatsDTO stats = dashboardService.getTesterDashboard();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/dev")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<DashboardStatsDTO> getDeveloperDashboard() {
        DashboardStatsDTO stats = dashboardService.getDeveloperDashboard();
        return ResponseEntity.ok(stats);
    }
}