
package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.Deposit;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepositRepository extends JpaRepository<Deposit, Long> {

    List<Deposit> findByMember_Id(Long memberId);

    List<Deposit> findByPeriod_Id(Long periodId);

    List<Deposit> findByMealGroup_Id(Long mealGroupId);

    List<Deposit> findByMember_IdAndPeriod_Id(Long memberId, Long periodId);

    @Query("SELECT COALESCE(SUM(d.amount), 0) " +
            "FROM Deposit d " +
            "WHERE d.member.id = :memberId " +
            "AND d.period.id = :periodId")
    BigDecimal getTotalDepositByMemberAndPeriod(
            @Param("memberId") Long memberId,
            @Param("periodId") Long periodId
    );

    @Query("SELECT COALESCE(SUM(d.amount), 0) " +
            "FROM Deposit d " +
            "WHERE d.period.id = :periodId")
    BigDecimal getTotalDepositByPeriod(@Param("periodId") Long periodId);
}
