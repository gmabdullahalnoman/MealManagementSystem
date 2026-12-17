package com.mealmanager.MealManagementSystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberRequest {

    @NotNull(message = "Meal group ID is required")
    private Long mealGroupId;

    @NotBlank(message = "Member name is required")
    @Size(max = 150, message = "Name cannot exceed 150 characters")
    private String name;

    @Email(message = "Invalid email address")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @Size(max = 50, message = "Role cannot exceed 50 characters")
    private String role;

    private Boolean isActive;
}
