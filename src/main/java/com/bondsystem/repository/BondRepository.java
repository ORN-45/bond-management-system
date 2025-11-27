package com.bondsystem.repository;

import com.bondsystem.entity.Bond;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BondRepository extends JpaRepository<Bond, Long> {
    
    // Find bonds by employee
    List<Bond> findByEmployeeId(Long employeeId);
    
    // Find bonds by status
    List<Bond> findByStatus(String status);
    Page<Bond> findByStatus(String status, Pageable pageable);
    
    // Find bonds expiring within a date range
    List<Bond> findByStatusAndEndDateBetween(String status, LocalDate startDate, LocalDate endDate);
    
    // Find bonds expiring on a specific date
    List<Bond> findByStatusAndEndDate(String status, LocalDate endDate);
    
    // Find bonds by department
    @Query("SELECT b FROM Bond b WHERE b.employee.department.id = :departmentId")
    List<Bond> findByDepartmentId(@Param("departmentId") Long departmentId);
    
    // Get total financial exposure (sum of all active bonds)
    @Query("SELECT COALESCE(SUM(b.bondValue), 0) FROM Bond b WHERE b.status = :status")
    BigDecimal getTotalFinancialExposure(@Param("status") String status);
    
    // Get financial exposure by department
    @Query("SELECT b.employee.department.id, b.employee.department.name, COALESCE(SUM(b.bondValue), 0) " +
           "FROM Bond b WHERE b.status = :status " +
           "GROUP BY b.employee.department.id, b.employee.department.name")
    List<Object[]> getFinancialExposureByDepartment(@Param("status") String status);
    
    // Count active bonds
    Long countByStatus(String status);
    
    // Count bonds expiring in a date range
    @Query("SELECT COUNT(b) FROM Bond b WHERE b.status = :status AND b.endDate BETWEEN :startDate AND :endDate")
    Long countBondsExpiringBetween(@Param("status") String status, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Get upcoming expiries (sorted by end date)
    @Query("SELECT b FROM Bond b WHERE b.status = 'ACTIVE' AND b.endDate >= :currentDate ORDER BY b.endDate ASC")
    List<Bond> getUpcomingExpiries(@Param("currentDate") LocalDate currentDate, Pageable pageable);
}
