package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface DepositRepository extends JpaRepository<Deposit, Long> {

    // Find all deposits of a member
    List<Deposit> findByMember_Id(Long memberId);

    // Find all deposits of a period
    List<Deposit> findByPeriod_Id(Long periodId);

    // Find all deposits of a meal group
    List<Deposit> findByMealGroupId(Long mealGroupId);

    // Find deposits of a member within a period
    List<Deposit> findByMember_IdAndPeriod_Id(Long memberId, Long periodId);

    // Calculate total deposit of a member in a period
    @Query("""
        SELECT COALESCE(SUM(d.amount), 0)
        FROM Deposit d
        WHERE d.member.id = :memberId
        AND d.period.id = :periodId
    """)
    BigDecimal getTotalDepositByMemberAndPeriod(
            @Param("memberId") Long memberId,
            @Param("periodId") Long periodId
    );

    // Calculate total deposits of a period
    @Query("""
        SELECT COALESCE(SUM(d.amount), 0)
        FROM Deposit d
        WHERE d.period.id = :periodId
    """)
    BigDecimal getTotalDepositByPeriod(@Param("periodId") Long periodId);
}
