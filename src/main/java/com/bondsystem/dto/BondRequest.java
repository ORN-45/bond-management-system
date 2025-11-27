package com.bondsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BondRequest {
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    // Training details
    @NotBlank(message = "Course name is required")
    private String courseName;
    
    private String trainingProvider;
    
    @NotNull(message = "Training cost is required")
    @Positive(message = "Training cost must be positive")
    private BigDecimal trainingCost;
    
    private LocalDate trainingStartDate;
    private LocalDate trainingEndDate;
    private LocalDate trainingCompletionDate;
    
    // Bond details
    @NotNull(message = "Bond value is required")
    @Positive(message = "Bond value must be positive")
    private BigDecimal bondValue;
    
    @NotNull(message = "Bond start date is required")
    private LocalDate bondStartDate;
    
    @NotNull(message = "Bond duration is required")
    @Positive(message = "Bond duration must be positive")
    private Integer durationMonths;
    
    private String notes;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTrainingProvider() {
        return trainingProvider;
    }

    public void setTrainingProvider(String trainingProvider) {
        this.trainingProvider = trainingProvider;
    }

    public BigDecimal getTrainingCost() {
        return trainingCost;
    }

    public void setTrainingCost(BigDecimal trainingCost) {
        this.trainingCost = trainingCost;
    }

    public LocalDate getTrainingStartDate() {
        return trainingStartDate;
    }

    public void setTrainingStartDate(LocalDate trainingStartDate) {
        this.trainingStartDate = trainingStartDate;
    }

    public LocalDate getTrainingEndDate() {
        return trainingEndDate;
    }

    public void setTrainingEndDate(LocalDate trainingEndDate) {
        this.trainingEndDate = trainingEndDate;
    }

    public LocalDate getTrainingCompletionDate() {
        return trainingCompletionDate;
    }

    public void setTrainingCompletionDate(LocalDate trainingCompletionDate) {
        this.trainingCompletionDate = trainingCompletionDate;
    }

    public BigDecimal getBondValue() {
        return bondValue;
    }

    public void setBondValue(BigDecimal bondValue) {
        this.bondValue = bondValue;
    }

    public LocalDate getBondStartDate() {
        return bondStartDate;
    }

    public void setBondStartDate(LocalDate bondStartDate) {
        this.bondStartDate = bondStartDate;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
