package com.mealmanager.MealManagementSystem.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberBalanceResponse {

    private Long memberId;

    private String memberName;

    private Long periodId;

    private BigDecimal totalMeals;

    private BigDecimal mealRate;

    private BigDecimal mealCost;

    private BigDecimal totalDeposits;

    private BigDecimal totalBazarExpense;

    private BigDecimal balance;

    private BigDecimal openingBalance;

    private BigDecimal closingBalance;

    private BigDecimal settlementAmount;

    private BigDecimal remainingBalance;

    private Boolean settlementRecorded;

    private Boolean carriedForward;
}
