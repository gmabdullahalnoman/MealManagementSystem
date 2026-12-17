package com.mealmanager.MealManagementSystem.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealLogResponse {

    private Long id;

    private Long mealGroupId;

    private Long periodId;

    private String periodName;

    private Long memberId;

    private String memberName;

    private LocalDate date;

    private BigDecimal mealCount;

    private OffsetDateTime createdAt;
}
