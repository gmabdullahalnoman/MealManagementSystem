package com.mealmanager.MealManagementSystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class BazarExpenseRequest {

    @NotNull(message = "Meal group ID is required")
    private Long mealGroupId;

    @NotNull(message = "Period ID is required")
    private Long periodId;

    @NotNull(message = "Member ID is required")
    private Long memberId;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal amount;

    private String remark;
}