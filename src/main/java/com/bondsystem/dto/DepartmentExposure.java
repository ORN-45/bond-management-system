package com.bondsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentExposure {
    private Long departmentId;
    private String departmentName;
    private BigDecimal totalExposure;
    private Long bondCount;
}
