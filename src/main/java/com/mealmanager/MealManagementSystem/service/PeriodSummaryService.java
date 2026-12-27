package com.mealmanager.MealManagementSystem.service;


import com.mealmanager.MealManagementSystem.dto.MemberBalanceResponse;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryRequest;
import com.mealmanager.MealManagementSystem.dto.PeriodSummaryResponse;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.entity.PeriodSummary;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.*;
import org.jspecify.annotations.NonNull;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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

        BigDecimal openingBalance = periodSummaryRepository
                .findByPeriodIdAndMemberId(period.getId(), member.getId())
                .map(PeriodSummary::getOpeningBalance)
                .orElse(BigDecimal.ZERO);

        BigDecimal balance = openingBalance
                .add(totalDeposits)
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
                .openingBalance(openingBalance)
                .closingBalance(balance)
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

                    PeriodSummary summary = periodSummaryRepository
                            .findByPeriodIdAndMemberId(period.getId(), member.getId())
                            .orElseGet(PeriodSummary::new);

                    BigDecimal openingBalance = summary.getOpeningBalance() == null
                            ? BigDecimal.ZERO
                            : summary.getOpeningBalance();

                    summary.setPeriod(period);
                    summary.setMember(member);
                    summary.setOpeningBalance(openingBalance);
                    summary.setTotalMeals(totalMeals);
                    summary.setMealRate(totals.mealRate());
                    summary.setMealCost(mealCost);
                    summary.setTotalDeposits(totalDeposits);

                    summary.setClosingBalance(
                            openingBalance.add(totalDeposits)
                                    .subtract(mealCost)
                                    .setScale(MONEY_SCALE, ROUNDING_MODE)
                    );

                    if (summary.getSettlementAmount() == null) {
                        summary.setSettlementAmount(BigDecimal.ZERO);
                    }

                    if (summary.getSettlementRecorded() == null) {
                        summary.setSettlementRecorded(false);
                    }

                    if (summary.getCarriedForward() == null) {
                        summary.setCarriedForward(false);
                    }

                    return summary;
                })
                .toList();

        periodSummaryRepository.saveAll(summaries);
    }

    @Transactional
    public MemberBalanceResponse settleMemberBalance(
            Long periodId,
            PeriodSummaryRequest request) {

        Period period = findPeriodById(periodId);

        if (!"completed".equals(period.getStatus())) {
            throw new BadRequestException(
                    "Settlement is allowed only for completed periods."
            );
        }

        PeriodSummary summary = periodSummaryRepository
                .findByPeriodIdAndMemberId(
                        periodId,
                        request.getMemberId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Period summary not found for this member."
                ));

        if (Boolean.TRUE.equals(summary.getSettlementRecorded())
                || Boolean.TRUE.equals(summary.getCarriedForward())) {
            throw new BadRequestException(
                    "This member's balance has already been processed."
            );
        }

        BigDecimal balance = summary.getClosingBalance();
        BigDecimal amount = getBigDecimal(request, balance);

        summary.setSettlementAmount(
                amount.setScale(MONEY_SCALE, ROUNDING_MODE)
        );
        summary.setSettlementDate(request.getSettlementDate());
        summary.setSettlementRemark(request.getSettlementRemark());
        summary.setSettlementRecorded(true);

        periodSummaryRepository.save(summary);

        BigDecimal remainingBalance = balance.subtract(amount)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        return MemberBalanceResponse.builder()
                .memberId(summary.getMember().getId())
                .memberName(summary.getMember().getName())
                .periodId(periodId)
                .totalMeals(summary.getTotalMeals())
                .mealRate(summary.getMealRate())
                .mealCost(summary.getMealCost())
                .totalDeposits(summary.getTotalDeposits())
                .balance(balance)
                .openingBalance(summary.getOpeningBalance())
                .closingBalance(balance)
                .settlementAmount(amount)
                .remainingBalance(remainingBalance)
                .settlementRecorded(true)
                .carriedForward(false)
                .build();
    }

    private static @NonNull BigDecimal getBigDecimal(PeriodSummaryRequest request, BigDecimal balance) {
        BigDecimal amount = request.getSettlementAmount();

        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new BadRequestException(
                    "Settlement amount cannot be zero."
            );
        }

        if (balance.compareTo(BigDecimal.ZERO) == 0
                || balance.signum() != amount.signum()) {
            throw new BadRequestException(
                    "Settlement amount must have the same sign as the balance."
            );
        }

        if (amount.abs().compareTo(balance.abs()) > 0) {
            throw new BadRequestException(
                    "Settlement amount cannot exceed the outstanding balance."
            );
        }
        return amount;
    }
    @Transactional
    public List<MemberBalanceResponse> carryForwardBalances(Long sourcePeriodId) {

        Period sourcePeriod =findPeriodById(sourcePeriodId);
        if (!"completed".equals(sourcePeriod.getStatus())) {
            throw new BadRequestException("Only completed periods can carry forward balances.");
        }

        Long mealGroupId = sourcePeriod.getMealGroup().getId();

        Period destinationPeriod = periodRepository
                .findByMealGroup_IdAndStatus(mealGroupId, "active")
                .orElseThrow(() -> new BadRequestException(
                        "No active destination period found for this meal group."
                ));

        if (sourcePeriod.getId().equals(destinationPeriod.getId())) {
            throw new BadRequestException("Source and destination periods cannot be the same.");
        }

        List<PeriodSummary> sourceSummaries =
                periodSummaryRepository.findByPeriodId(sourcePeriodId);

        List<MemberBalanceResponse> responses = new ArrayList<>();

        for (PeriodSummary summary : sourceSummaries) {

            if (Boolean.TRUE.equals(summary.getCarriedForward())) {
                continue;
            }

            BigDecimal settlementAmount = summary.getSettlementAmount() == null
                    ? BigDecimal.ZERO
                    : summary.getSettlementAmount();

            BigDecimal remainingBalance = summary.getClosingBalance()
                    .subtract(settlementAmount)
                    .setScale(MONEY_SCALE, ROUNDING_MODE);

            if (remainingBalance.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            PeriodSummary destinationSummary = periodSummaryRepository
                    .findByPeriodIdAndMemberId(
                            destinationPeriod.getId(),
                            summary.getMember().getId()
                    )
                    .orElseGet(() -> {
                        PeriodSummary newSummary = new PeriodSummary();
                        newSummary.setPeriod(destinationPeriod);
                        newSummary.setMember(summary.getMember());
                        newSummary.setTotalMeals(BigDecimal.ZERO);
                        newSummary.setMealRate(BigDecimal.ZERO);
                        newSummary.setMealCost(BigDecimal.ZERO);
                        newSummary.setTotalDeposits(BigDecimal.ZERO);
                        newSummary.setClosingBalance(BigDecimal.ZERO);
                        newSummary.setSettlementAmount(BigDecimal.ZERO);
                        newSummary.setSettlementRecorded(false);
                        newSummary.setCarriedForward(false);
                        return newSummary;
                    });

            destinationSummary.setOpeningBalance(remainingBalance);
            periodSummaryRepository.save(destinationSummary);

            summary.setCarriedForward(true);
            periodSummaryRepository.save(summary);

            responses.add(MemberBalanceResponse.builder()
                    .memberId(summary.getMember().getId())
                    .memberName(summary.getMember().getName())
                    .periodId(sourcePeriodId)
                    .openingBalance(summary.getOpeningBalance())
                    .closingBalance(summary.getClosingBalance())
                    .settlementAmount(settlementAmount)
                    .remainingBalance(remainingBalance)
                    .settlementRecorded(Boolean.TRUE.equals(summary.getSettlementRecorded()))
                    .carriedForward(true)
                    .build());
        }

        return responses;
    }
}


