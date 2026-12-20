
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.PeriodRequest;
import com.mealmanager.MealManagementSystem.dto.PeriodResponse;
import com.mealmanager.MealManagementSystem.service.PeriodService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/periods")
@RequiredArgsConstructor
public class PeriodController {

    private final PeriodService periodService;

    // Create period
    @PostMapping
    public ResponseEntity<PeriodResponse> createPeriod(
            @Valid @RequestBody PeriodRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(periodService.createPeriod(request));
    }

    // Get all periods of a group
    @GetMapping("/group/{mealGroupId}")
    public ResponseEntity<List<PeriodResponse>> getPeriodsByGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                periodService.getPeriodsByGroup(mealGroupId));
    }

    // Get active period of a group
    @GetMapping("/group/{mealGroupId}/active")
    public ResponseEntity<PeriodResponse> getActivePeriod(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                periodService.getActivePeriod(mealGroupId));
    }

    // Get period by ID
    @GetMapping("/{id}")
    public ResponseEntity<PeriodResponse> getPeriodById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(periodService.getPeriodById(id));
    }

    // Update period
    @PutMapping("/{id}")
    public ResponseEntity<PeriodResponse> updatePeriod(
            @PathVariable @Positive Long id,
            @Valid @RequestBody PeriodRequest request) {

        return ResponseEntity.ok(
                periodService.updatePeriod(id, request));
    }

    // Close period
    @PatchMapping("/{id}/close")
    public ResponseEntity<PeriodResponse> closePeriod(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(periodService.closePeriod(id));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<PeriodResponse> activatePeriod(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(periodService.activatePeriod(id));
    }

    // Delete period
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePeriod(
            @PathVariable @Positive Long id) {

        periodService.deletePeriod(id);

        return ResponseEntity.noContent().build();
    }
}
