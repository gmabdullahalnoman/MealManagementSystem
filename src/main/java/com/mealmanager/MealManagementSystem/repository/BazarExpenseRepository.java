package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.BazarExpense;
import com.mealmanager.MealManagementSystem.entity.MealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BazarExpenseRepository extends JpaRepository<BazarExpense, Long> {

    // Find expenses by member
    List<BazarExpense> findByMember_Id(Long memberId);

    // Find expenses by period
    List<BazarExpense> findByPeriod_Id(Long periodId);

    Optional<MealLog> findByPeriod_IdAndMember_IdAndDate(Long periodId, Long memberId, LocalDate date);
    List<BazarExpense> findByMealGroup_Id(Long mealGroupId);
    // Find expenses by member within a period
    List<BazarExpense> findByMember_IdAndPeriod_Id(Long memberId, Long periodId);

    // Calculate total bazar expense of a period
    @Query("""
        SELECT COALESCE(SUM(b.amount), 0)
        FROM BazarExpense b
        WHERE b.period.id = :periodId
    """)
    BigDecimal getTotalExpenseByPeriod(@Param("periodId") Long periodId);

    // Calculate total bazar expense by member in a period
    @Query("""
        SELECT COALESCE(SUM(b.amount), 0)
        FROM BazarExpense b
        WHERE b.member.id = :memberId
        AND b.period.id = :periodId
    """)
    BigDecimal getTotalExpenseByMemberAndPeriod(
            @Param("memberId") Long memberId,
            @Param("periodId") Long periodId
    );
}
