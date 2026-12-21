
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.BazarExpenseRequest;
import com.mealmanager.MealManagementSystem.dto.BazarExpenseResponse;
import com.mealmanager.MealManagementSystem.service.BazarExpenseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/bazarexpenses")
@RequiredArgsConstructor
public class BazarExpenseController {

    private final BazarExpenseService bazarExpenseService;

    // Add bazar expense
    @PostMapping
    public ResponseEntity<BazarExpenseResponse> addBazarExpense(
            @Valid @RequestBody BazarExpenseRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bazarExpenseService.addBazarExpense(request));
    }

    // Get expenses by member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BazarExpenseResponse>> getExpensesByMember(
            @PathVariable @Positive Long memberId) {

        return ResponseEntity.ok(
                bazarExpenseService.getExpensesByMember(memberId));
    }

    // Get expenses by period
    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<BazarExpenseResponse>> getExpensesByPeriod(
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                bazarExpenseService.getExpensesByPeriod(periodId));
    }

    // Get expenses by meal group
    @GetMapping("/group/{mealGroupId}")
    public ResponseEntity<List<BazarExpenseResponse>> getExpensesByMealGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                bazarExpenseService.getExpensesByMealGroup(mealGroupId));
    }

    // Get expenses by member and period
    @GetMapping("/member/{memberId}/period/{periodId}")
    public ResponseEntity<List<BazarExpenseResponse>>
    getExpensesByMemberAndPeriod(
            @PathVariable @Positive Long memberId,
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                bazarExpenseService.getExpensesByMemberAndPeriod(
                        memberId, periodId));
    }

    // Get expense by ID
    @GetMapping("/{id}")
    public ResponseEntity<BazarExpenseResponse> getBazarExpenseById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                bazarExpenseService.getBazarExpenseById(id));
    }

    // Get total expense of a period
    @GetMapping("/period/{periodId}/total")
    public ResponseEntity<BigDecimal> getTotalExpenseByPeriod(
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                bazarExpenseService.getTotalExpenseByPeriod(periodId));
    }

    // Get total expense of a member within a period
    @GetMapping("/member/{memberId}/period/{periodId}/total")
    public ResponseEntity<BigDecimal>
    getTotalExpenseByMemberAndPeriod(
            @PathVariable @Positive Long memberId,
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                bazarExpenseService.getTotalExpenseByMemberAndPeriod(
                        memberId, periodId));
    }

    // Update bazar expense
    @PutMapping("/{id}")
    public ResponseEntity<BazarExpenseResponse> updateBazarExpense(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BazarExpenseRequest request) {

        return ResponseEntity.ok(
                bazarExpenseService.updateBazarExpense(id, request));
    }

    // Delete bazar expense
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBazarExpense(
            @PathVariable @Positive Long id) {

        bazarExpenseService.deleteBazarExpense(id);
        return ResponseEntity.noContent().build();
    }
}
