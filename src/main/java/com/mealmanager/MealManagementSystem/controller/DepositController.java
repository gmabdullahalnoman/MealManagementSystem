
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.DepositRequest;
import com.mealmanager.MealManagementSystem.dto.DepositResponse;
import com.mealmanager.MealManagementSystem.service.DepositService;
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
@RequestMapping("/api/v1/deposits")
@RequiredArgsConstructor
public class DepositController {

    private final DepositService depositService;

    // Add deposit
    @PostMapping
    public ResponseEntity<DepositResponse> addDeposit(
            @Valid @RequestBody DepositRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(depositService.addDeposit(request));
    }

    // Get deposits by member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<DepositResponse>> getDepositsByMember(
            @PathVariable @Positive Long memberId) {

        return ResponseEntity.ok(
                depositService.getDepositsByMember(memberId));
    }

    // Get deposits by period
    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<DepositResponse>> getDepositsByPeriod(
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                depositService.getDepositsByPeriod(periodId));
    }

    // Get deposits by meal group
    @GetMapping("/group/{mealGroupId}")
    public ResponseEntity<List<DepositResponse>> getDepositsByMealGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                depositService.getDepositsByMealGroup(mealGroupId));
    }

    // Get deposits by member and period
    @GetMapping("/member/{memberId}/period/{periodId}")
    public ResponseEntity<List<DepositResponse>>
    getDepositsByMemberAndPeriod(
            @PathVariable @Positive Long memberId,
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                depositService.getDepositsByMemberAndPeriod(
                        memberId, periodId));
    }

    // Get deposit by ID
    @GetMapping("/{id}")
    public ResponseEntity<DepositResponse> getDepositById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                depositService.getDepositById(id));
    }

    // Get total deposit of a member in a period
    @GetMapping("/member/{memberId}/period/{periodId}/total")
    public ResponseEntity<BigDecimal> getTotalDepositByMemberAndPeriod(
            @PathVariable @Positive Long memberId,
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                depositService.getTotalDepositByMemberAndPeriod(
                        memberId, periodId));
    }

    // Get total deposits of a period
    @GetMapping("/period/{periodId}/total")
    public ResponseEntity<BigDecimal> getTotalDepositByPeriod(
            @PathVariable @Positive Long periodId) {

        return ResponseEntity.ok(
                depositService.getTotalDepositByPeriod(periodId));
    }

    // Update deposit
    @PutMapping("/{id}")
    public ResponseEntity<DepositResponse> updateDeposit(
            @PathVariable @Positive Long id,
            @Valid @RequestBody DepositRequest request) {

        return ResponseEntity.ok(
                depositService.updateDeposit(id, request));
    }

    // Delete deposit
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeposit(
            @PathVariable @Positive Long id) {

        depositService.deleteDeposit(id);
        return ResponseEntity.noContent().build();
    }
}
