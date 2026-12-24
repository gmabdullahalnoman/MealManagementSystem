
package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.PeriodSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodSummaryRepository
        extends JpaRepository<PeriodSummary, Long> {

    List<PeriodSummary> findByPeriodId(Long periodId);

    Optional<PeriodSummary> findByPeriodIdAndMemberId(
            Long periodId,
            Long memberId
    );

    boolean existsByPeriodIdAndMemberId(
            Long periodId,
            Long memberId
    );
}
