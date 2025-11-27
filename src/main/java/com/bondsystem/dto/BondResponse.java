package com.bondsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BondResponse {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String employeeNumber;
    private String department;
    private String position;
    
    private Long trainingId;
    private String courseName;
    private String trainingProvider;
    private BigDecimal trainingCost;
    private LocalDate trainingCompletionDate;
    
    private BigDecimal bondValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer durationMonths;
    private String status;
    private String documentPath;
    private String notes;
    
    private Integer remainingDays;
    private Integer progressPercentage;
}
