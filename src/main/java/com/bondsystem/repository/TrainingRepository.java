package com.bondsystem.repository;

import com.bondsystem.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TrainingRepository extends JpaRepository<Training, Long> {
    List<Training> findByCostGreaterThanEqual(BigDecimal cost);
    List<Training> findByProvider(String provider);
}
