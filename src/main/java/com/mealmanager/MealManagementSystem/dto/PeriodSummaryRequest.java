
package com.mealmanager.MealManagementSystem.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PeriodSummaryRequest {

    @NotNull(message = "Member ID is required")
    private Long memberId;

    @NotNull(message = "Settlement amount is required")
    @Digits(
            integer = 10,
            fraction = 2,
            message = "Settlement amount must have at most 10 integer digits and 2 decimal places"
    )
    private BigDecimal settlementAmount;

    @NotNull(message = "Settlement date is required")
    private LocalDate settlementDate;

    @Size(max = 500, message = "Settlement remark cannot exceed 500 characters")
    private String settlementRemark;
}
