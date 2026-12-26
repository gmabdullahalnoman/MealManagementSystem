package com.mealmanager.MealManagementSystem.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeriodSummaryResponse {

    private Long periodId;

    private String periodName;

    private String status;

    private BigDecimal totalMeals;

    private BigDecimal totalBazarExpense;

    private BigDecimal totalDeposits;

    private BigDecimal mealRate;

    private List<MemberBalanceResponse> memberBalances;

    private Boolean summarySaved;
}
