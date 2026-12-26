package com.mealmanager.MealManagementSystem.service;


import com.mealmanager.MealManagementSystem.dto.MemberBalanceResponse;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryResponse;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.entity.PeriodSummary;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PeriodSummaryService {

    private static final int RATE_SCALE = 4;
    private static final int MONEY_SCALE = 2;

    private static final RoundingMode ROUNDING_MODE =
            RoundingMode.HALF_UP;

    private final PeriodRepository periodRepository;
    private final MemberRepository memberRepository;
    private final MealLogRepository mealLogRepository;
    private final DepositRepository depositRepository;
    private final BazarExpenseRepository bazarExpenseRepository;
    private final PeriodSummaryRepository periodSummaryRepository;

    // Holds period-level aggregate values
    private record PeriodTotals(
            BigDecimal totalMeals,
            BigDecimal totalBazarExpense,
            BigDecimal totalDeposits,
            BigDecimal mealRate
    ) {}

    // Get complete period summary
    public PeriodSummaryResponse getPeriodSummary(Long periodId) {

        Period period = findPeriodById(periodId);

        PeriodTotals totals = getPeriodTotals(periodId);

        List<MemberBalanceResponse> memberBalances =
                memberRepository.findByMealGroup_Id(
                                period.getMealGroup().getId()
                        )
                        .stream()
                        .map(member -> calculateMemberBalance(
                                member,
                                period,
                                totals.mealRate(),
                                totals.totalBazarExpense()
                        ))
                        .toList();

        return PeriodSummaryResponse.builder()
                .periodId(period.getId())
                .periodName(period.getName())
                .status(period.getStatus())
                .totalMeals(totals.totalMeals())
                .totalBazarExpense(totals.totalBazarExpense())
                .totalDeposits(totals.totalDeposits())
                .mealRate(totals.mealRate())
                .memberBalances(memberBalances)
                .build();
    }

    // Get individual member balance
    public MemberBalanceResponse getMemberBalance(
            Long periodId,
            Long memberId) {

        Period period = findPeriodById(periodId);

        Member member = findMemberById(memberId);

        if (!member.getMealGroup().getId()
                .equals(period.getMealGroup().getId())) {

            throw new BadRequestException(
                    "Member does not belong to this period's meal group."
            );
        }

        PeriodTotals totals = getPeriodTotals(periodId);

        BigDecimal totalMeals = meal(
                mealLogRepository.getTotalMealByMemberAndPeriod(
                        memberId,
                        periodId
                )
        );

        BigDecimal totalDeposits = money(
                depositRepository.getTotalDepositByMemberAndPeriod(
                        memberId,
                        periodId
                )
        );

        return calculateMemberBalance(
                member,
                period,
                totals.mealRate(),
                totals.totalBazarExpense(),
                totalMeals,
                totalDeposits
        );
    }

    // Get period-level aggregate values
    private PeriodTotals getPeriodTotals(Long periodId) {

        BigDecimal totalMeals = meal(
                mealLogRepository.getTotalMealByPeriod(periodId)
        );

        BigDecimal totalBazarExpense = money(
                bazarExpenseRepository.getTotalExpenseByPeriod(periodId)
        );

        BigDecimal totalDeposits = money(
                depositRepository.getTotalDepositByPeriod(periodId)
        );

        BigDecimal mealRate = calculateMealRate(
                totalBazarExpense,
                totalMeals
        );

        return new PeriodTotals(
                totalMeals,
                totalBazarExpense,
                totalDeposits,
                mealRate
        );
    }

    // Calculate member balance
    private MemberBalanceResponse calculateMemberBalance(
            Member member,
            Period period,
            BigDecimal mealRate,
            BigDecimal totalBazarExpense) {

        BigDecimal totalMeals = meal(
                mealLogRepository.getTotalMealByMemberAndPeriod(
                        member.getId(),
                        period.getId()
                )
        );

        BigDecimal totalDeposits = money(
                depositRepository.getTotalDepositByMemberAndPeriod(
                        member.getId(),
                        period.getId()
                )
        );

        return calculateMemberBalance(
                member,
                period,
                mealRate,
                totalBazarExpense,
                totalMeals,
                totalDeposits
        );
    }

    // Build member balance response
    private MemberBalanceResponse calculateMemberBalance(
            Member member,
            Period period,
            BigDecimal mealRate,
            BigDecimal totalBazarExpense,
            BigDecimal totalMeals,
            BigDecimal totalDeposits) {

        BigDecimal mealCost = totalMeals
                .multiply(mealRate)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        BigDecimal balance = totalDeposits
                .subtract(mealCost)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        return MemberBalanceResponse.builder()
                .memberId(member.getId())
                .memberName(member.getName())
                .periodId(period.getId())
                .totalMeals(totalMeals)
                .mealRate(mealRate)
                .mealCost(mealCost)
                .totalDeposits(totalDeposits)
                .totalBazarExpense(totalBazarExpense)
                .balance(balance)
                .build();
    }

    // Calculate meal rate
    private BigDecimal calculateMealRate(
            BigDecimal totalBazarExpense,
            BigDecimal totalMeals) {

        if (totalMeals.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(RATE_SCALE);
        }

        return totalBazarExpense.divide(
                totalMeals,
                RATE_SCALE,
                ROUNDING_MODE
        );
    }

    // Normalize meal quantity
    private BigDecimal meal(BigDecimal amount) {

        return zeroIfNull(amount)
                .setScale(MONEY_SCALE, ROUNDING_MODE);
    }

    // Normalize currency
    private BigDecimal money(BigDecimal amount) {

        return zeroIfNull(amount)
                .setScale(MONEY_SCALE, ROUNDING_MODE);
    }

    // Handle null aggregate values
    private BigDecimal zeroIfNull(BigDecimal value) {

        return value == null ? BigDecimal.ZERO : value;
    }

    // Find period
    private Period findPeriodById(Long id) {

        return periodRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Period not found with ID: " + id
                        )
                );
    }

    // Find member
    private Member findMemberById(Long id) {

        return memberRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Member not found with ID: " + id
                        )
                );
    }
    @Transactional
    public void saveFinalPeriodSummary(Period period) {

        if (!periodSummaryRepository.findByPeriodId(period.getId()).isEmpty()) {
            throw new BadRequestException(
                    "Period summary has already been saved."
            );
        }

        PeriodTotals totals = getPeriodTotals(period.getId());

        List<PeriodSummary> summaries = memberRepository
                .findByMealGroup_Id(period.getMealGroup().getId())
                .stream()
                .map(member -> {

                    BigDecimal totalMeals = meal(
                            mealLogRepository.getTotalMealByMemberAndPeriod(
                                    member.getId(), period.getId()
                            )
                    );

                    BigDecimal totalDeposits = money(
                            depositRepository.getTotalDepositByMemberAndPeriod(
                                    member.getId(), period.getId()
                            )
                    );

                    BigDecimal mealCost = totalMeals
                            .multiply(totals.mealRate())
                            .setScale(MONEY_SCALE, ROUNDING_MODE);

                    PeriodSummary summary = new PeriodSummary();

                    summary.setPeriod(period);
                    summary.setMember(member);
                    summary.setOpeningBalance(BigDecimal.ZERO);
                    summary.setTotalMeals(totalMeals);
                    summary.setMealRate(totals.mealRate());
                    summary.setMealCost(mealCost);
                    summary.setTotalDeposits(totalDeposits);
                    summary.setClosingBalance(
                            totalDeposits.subtract(mealCost)
                                    .setScale(MONEY_SCALE, ROUNDING_MODE)
                    );
                    summary.setSettlementAmount(BigDecimal.ZERO);
                    summary.setSettlementRecorded(false);
                    summary.setCarriedForward(false);

                    return summary;
                })
                .toList();

        periodSummaryRepository.saveAll(summaries);
    }
}


