package com.bondsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Long activeBondsCount;
    private BigDecimal totalFinancialExposure;
    private Long bondsExpiringThisMonth;
    private Long bondsExpiringSoon; // Next 90 days
}
