package com.bondsystem.controller;

import com.bondsystem.dto.DashboardStats;
import com.bondsystem.dto.DepartmentExposure;
import com.bondsystem.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getDashboardStatistics() {
        DashboardStats stats = dashboardService.getDashboardStatistics();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/financial-exposure-by-department")
    public ResponseEntity<List<DepartmentExposure>> getFinancialExposureByDepartment() {
        List<DepartmentExposure> exposures = dashboardService.getFinancialExposureByDepartment();
        return ResponseEntity.ok(exposures);
    }
}
