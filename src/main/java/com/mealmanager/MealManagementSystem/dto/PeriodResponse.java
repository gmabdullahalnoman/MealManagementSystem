package com.mealmanager.MealManagementSystem.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeriodResponse {

    private Long id;

    private Long mealGroupId;

    private String mealGroupName;

    private String name;

    private LocalDate startDate;

    private LocalDate endDate;

    private String status;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
