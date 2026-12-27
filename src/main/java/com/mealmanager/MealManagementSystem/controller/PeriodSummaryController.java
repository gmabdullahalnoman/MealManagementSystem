
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.MemberBalanceResponse;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryRequest;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryResponse;
import com.mealmanager.MealManagementSystem.service.PeriodSummaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/periodsummaries")
@RequiredArgsConstructor
public class PeriodSummaryController {

    private final PeriodSummaryService periodSummaryService;

    // Get complete period summary
    @GetMapping("/{periodId}")
    public PeriodSummaryResponse getPeriodSummary(
            @PathVariable @Positive Long periodId) {

        return periodSummaryService.getPeriodSummary(periodId);
    }

    // Get individual member balance for a period
    @GetMapping("/{periodId}/members/{memberId}")
    public MemberBalanceResponse getMemberBalance(
            @PathVariable @Positive Long periodId,
            @PathVariable @Positive Long memberId) {

        return periodSummaryService.getMemberBalance(
                periodId,
                memberId
        );
    }

    @PostMapping("/{periodId}/settlements")
    public MemberBalanceResponse settleMemberBalance(
            @PathVariable @Positive Long periodId,
            @Valid @RequestBody PeriodSummaryRequest request) {

        return periodSummaryService.settleMemberBalance(
                periodId,
                request
        );
    }
    @PostMapping("/{periodId}/carryforward")
    public ResponseEntity<List<MemberBalanceResponse>> carryForwardBalances(
            @PathVariable Long periodId) {

        return ResponseEntity.ok(
                periodSummaryService.carryForwardBalances(periodId)
        );
    }
}
