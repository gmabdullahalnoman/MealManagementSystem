package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.MealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealLogRepository extends JpaRepository<MealLog, Long> {

    // Find all meal logs of a member
    List<MealLog> findByMember_Id(Long memberId);

    // Find all meal logs of a period
    List<MealLog> findByPeriod_Id(Long periodId);

    // Find meal logs of a member in a period
    List<MealLog> findByMember_IdAndPeriod_Id(Long memberId, Long periodId);

    // Find meal logs for a specific date in a period
    List<MealLog> findByPeriod_IdAndDate(Long periodId, LocalDate date);

    List<MealLog> findByPeriod_MealGroup_Id(Long mealGroupId);

    // Calculate total meals of a member in a period
    @Query("""
        SELECT COALESCE(SUM(m.mealCount), 0)
        FROM MealLog m
        WHERE m.member.id = :memberId
        AND m.period.id = :periodId
    """)
    BigDecimal getTotalMealByMemberAndPeriod(
            @Param("memberId") Long memberId,
            @Param("periodId") Long periodId
    );

    // Calculate total meals of a period
    @Query("""
        SELECT COALESCE(SUM(m.mealCount), 0)
        FROM MealLog m
        WHERE m.period.id = :periodId
    """)
    BigDecimal getTotalMealByPeriod(@Param("periodId") Long periodId);

    Optional<MealLog> findByPeriod_IdAndMember_IdAndDate(Long periodId, Long memberId, LocalDate date);
}
