package com.mealmanager.MealManagementSystem.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealGroupResponse {

    private Long id;

    private String name;

    private String location;

    private String inviteCode;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}