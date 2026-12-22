
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.MealLogRequest;
import com.mealmanager.MealManagementSystem.dto.MealLogResponse;
import com.mealmanager.MealManagementSystem.service.MealLogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/meal-logs")
@RequiredArgsConstructor
public class MealLogController {

    private final MealLogService mealLogService;

    // Add meal log
    @PostMapping
    public ResponseEntity<MealLogResponse> addMealLog(
            @Valid @RequestBody MealLogRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealLogService.addMealLog(request));
    }

    // Get meal logs by member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<MealLogResponse>> getMealLogsByMember(
            @PathVariable @Positive Long memberId) {

        return ResponseEntity.ok(
                mealLogService.getMealLogsByMember(memberId));
    }

    // Get meal logs by period
    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<MealLogResponse>> getMealLogsByPeriod(
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                mealLogService.getMealLogsByPeriod(periodId));
    }

    // Get meal logs by group
    @GetMapping("/group/{mealGroupId}")
    public ResponseEntity<List<MealLogResponse>> getMealLogsByGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                mealLogService.getMealLogsByGroup(mealGroupId));
    }

    // Get meal logs by member and period
    @GetMapping("/member/{memberId}/period/{periodId}")
    public ResponseEntity<List<MealLogResponse>>
    getMealLogsByMemberAndPeriod(
            @PathVariable @Positive Long memberId,
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                mealLogService.getMealLogsByMemberAndPeriod(
                        memberId, periodId));
    }

    // Get meal log by ID
    @GetMapping("/{id}")
    public ResponseEntity<MealLogResponse> getMealLogById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                mealLogService.getMealLogById(id));
    }

    // Update meal log
    @PutMapping("/{id}")
    public ResponseEntity<MealLogResponse> updateMealLog(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MealLogRequest request) {

        return ResponseEntity.ok(
                mealLogService.updateMealLog(id, request));
    }

    // Delete meal log
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealLog(
            @PathVariable @Positive Long id) {

        mealLogService.deleteMealLog(id);
        return ResponseEntity.noContent().build();
    }
}
