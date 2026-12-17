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
public class MealLogRequest {

    @NotNull(message = "Meal group ID is required")
    private Long mealGroupId;

    @NotNull(message = "Period ID is required")
    private Long periodId;

    @NotNull(message = "Member ID is required")
    private Long memberId;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Meal count is required")
    @DecimalMin(value = "0.00", message = "Meal count cannot be negative")
    @Digits(integer = 4, fraction = 2, message = "Meal count must have at most 4 integer digits and 2 decimal places")
    private BigDecimal mealCount;
}
