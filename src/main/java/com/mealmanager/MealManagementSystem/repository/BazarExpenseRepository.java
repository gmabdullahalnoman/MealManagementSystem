
package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.BazarExpense;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BazarExpenseRepository extends JpaRepository<BazarExpense, Long> {

    List<BazarExpense> findByMember_Id(Long memberId);

    List<BazarExpense> findByPeriod_Id(Long periodId);

    List<BazarExpense> findByMealGroup_Id(Long mealGroupId);

    List<BazarExpense> findByMember_IdAndPeriod_Id(Long memberId, Long periodId);

    @Query("SELECT COALESCE(SUM(b.amount), 0) " +
            "FROM BazarExpense b " +
            "WHERE b.period.id = :periodId")
    BigDecimal getTotalExpenseByPeriod(@Param("periodId") Long periodId);

    @Query("SELECT COALESCE(SUM(b.amount), 0) " +
            "FROM BazarExpense b " +
            "WHERE b.member.id = :memberId " +
            "AND b.period.id = :periodId")
    BigDecimal getTotalExpenseByMemberAndPeriod(
            @Param("memberId") Long memberId,
            @Param("periodId") Long periodId
    );
}
