package com.mealmanager.MealManagementSystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositResponse {

    private Long id;

    private Long mealGroupId;

    private Long periodId;

    private String periodName;

    private Long memberId;

    private String memberName;

    private LocalDate date;

    private BigDecimal amount;

    private String remark;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
