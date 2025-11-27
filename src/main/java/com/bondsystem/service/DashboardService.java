package com.bondsystem.service;

import com.bondsystem.dto.DashboardStats;
import com.bondsystem.dto.DepartmentExposure;
import com.bondsystem.repository.BondRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {
    
    @Autowired
    private BondRepository bondRepository;
    
    public DashboardStats getDashboardStatistics() {
        DashboardStats stats = new DashboardStats();
        
        // Active bonds count
        Long activeBondsCount = bondRepository.countByStatus("ACTIVE");
        stats.setActiveBondsCount(activeBondsCount);
        
        // Total financial exposure
        BigDecimal totalExposure = bondRepository.getTotalFinancialExposure("ACTIVE");
        stats.setTotalFinancialExposure(totalExposure);
        
        // Bonds expiring this month
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        Long expiringThisMonth = bondRepository.countBondsExpiringBetween("ACTIVE", startOfMonth, endOfMonth);
        stats.setBondsExpiringThisMonth(expiringThisMonth);
        
        // Bonds expiring in next 90 days
        LocalDate ninetyDaysLater = now.plusDays(90);
        Long expiringSoon = bondRepository.countBondsExpiringBetween("ACTIVE", now, ninetyDaysLater);
        stats.setBondsExpiringSoon(expiringSoon);
        
        return stats;
    }
    
    public List<DepartmentExposure> getFinancialExposureByDepartment() {
        List<Object[]> results = bondRepository.getFinancialExposureByDepartment("ACTIVE");
        List<DepartmentExposure> exposures = new ArrayList<>();
        
        for (Object[] result : results) {
            Long deptId = (Long) result[0];
            String deptName = (String) result[1];
            BigDecimal totalExposure = (BigDecimal) result[2];
            
            DepartmentExposure exposure = new DepartmentExposure();
            exposure.setDepartmentId(deptId);
            exposure.setDepartmentName(deptName);
            exposure.setTotalExposure(totalExposure);
            
            exposures.add(exposure);
        }
        
        return exposures;
    }
}
