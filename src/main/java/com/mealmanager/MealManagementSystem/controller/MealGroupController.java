
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.MealGroupRequest;
import com.mealmanager.MealManagementSystem.dto.MealGroupResponse;
import com.mealmanager.MealManagementSystem.service.MealGroupService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/meal-groups")
@RequiredArgsConstructor
public class MealGroupController {

    private final MealGroupService mealGroupService;

    // Create a meal group
    @PostMapping
    public ResponseEntity<MealGroupResponse> createGroup(
            @Valid @RequestBody MealGroupRequest request) {

        MealGroupResponse response = mealGroupService.createGroup(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all meal groups
    @GetMapping
    public ResponseEntity<List<MealGroupResponse>> getAllGroups() {

        return ResponseEntity.ok(mealGroupService.getAllGroups());
    }

    // Get meal group by ID
    @GetMapping("/{id}")
    public ResponseEntity<MealGroupResponse> getGroupById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(mealGroupService.getGroupById(id));
    }

    // Get meal group by invite code
    @GetMapping("/invite/{inviteCode}")
    public ResponseEntity<MealGroupResponse> getGroupByInviteCode(
            @PathVariable @NotBlank String inviteCode) {

        return ResponseEntity.ok(
                mealGroupService.getGroupByInviteCode(inviteCode.trim().toUpperCase())
        );
    }

    // Update a meal group
    @PutMapping("/{id}")
    public ResponseEntity<MealGroupResponse> updateGroup(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MealGroupRequest request) {

        return ResponseEntity.ok(
                mealGroupService.updateGroup(id, request)
        );
    }

    // Delete a meal group
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable @Positive Long id) {

        mealGroupService.deleteGroup(id);

        return ResponseEntity.noContent().build();
    }
}
