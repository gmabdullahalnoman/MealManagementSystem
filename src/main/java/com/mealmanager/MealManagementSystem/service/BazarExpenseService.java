package com.mealmanager.MealManagementSystem.service;


import com.mealmanager.MealManagementSystem.dto.BazarExpenseRequest;
import com.mealmanager.MealManagementSystem.dto.BazarExpenseResponse;
import com.mealmanager.MealManagementSystem.entity.BazarExpense;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.BusinessRuleException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.BazarExpenseRepository;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import com.mealmanager.MealManagementSystem.repository.MemberRepository;
import com.mealmanager.MealManagementSystem.repository.PeriodRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BazarExpenseService {

    private final BazarExpenseRepository bazarExpenseRepository;
    private final MealGroupRepository mealGroupRepository;
    private final PeriodRepository periodRepository;
    private final MemberRepository memberRepository;

    // Add bazar expense
    public BazarExpenseResponse addBazarExpense(
            BazarExpenseRequest request) {

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateExpenseRelations(mealGroup, period, member);

        validateActivePeriod(period);

        validateActiveMember(member);

        validateExpenseDate(request.getDate(), period);

        validateAmount(request.getAmount());

        BazarExpense expense = new BazarExpense();

        expense.setMealGroup(mealGroup);
        expense.setPeriod(period);
        expense.setMember(member);
        expense.setDate(request.getDate());
        expense.setAmount(request.getAmount());
        expense.setRemark(
                request.getRemark() == null
                        ? null
                        : request.getRemark().trim()
        );

        return mapToResponse(
                bazarExpenseRepository.save(expense)
        );
    }

    // Get expenses by member
    @Transactional(readOnly = true)
    public List<BazarExpenseResponse> getExpensesByMember(Long memberId) {

        findMemberById(memberId);

        return bazarExpenseRepository.findByMember_Id(memberId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get expenses by period
    @Transactional(readOnly = true)
    public List<BazarExpenseResponse> getExpensesByPeriod(Long periodId) {

        findPeriodById(periodId);

        return bazarExpenseRepository.findByPeriod_Id(periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get expenses by meal group
    @Transactional(readOnly = true)
    public List<BazarExpenseResponse> getExpensesByMealGroup(
            Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return bazarExpenseRepository.findByMealGroup_Id(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get expenses by member within a period
    @Transactional(readOnly = true)
    public List<BazarExpenseResponse> getExpensesByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        return bazarExpenseRepository
                .findByMember_IdAndPeriod_Id(memberId, periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get expense by ID
    @Transactional(readOnly = true)
    public BazarExpenseResponse getBazarExpenseById(Long id) {

        BazarExpense expense = findBazarExpenseById(id);

        return mapToResponse(expense);
    }

    // Get total expense of a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenseByPeriod(Long periodId) {

        findPeriodById(periodId);

        return bazarExpenseRepository.getTotalExpenseByPeriod(periodId);
    }

    // Get total expense of a member within a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenseByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        return bazarExpenseRepository
                .getTotalExpenseByMemberAndPeriod(memberId, periodId);
    }

    // Update bazar expense
    public BazarExpenseResponse updateBazarExpense(
            Long id, BazarExpenseRequest request) {

        BazarExpense expense = findBazarExpenseById(id);

        if (!expense.getMealGroup().getId()
                .equals(request.getMealGroupId())) {

            throw new BadRequestException(
                    "Bazar expense cannot be reassigned to another meal group."
            );
        }

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateExpenseRelations(expense.getMealGroup(), period, member);

        validateActivePeriod(period);

        validateActiveMember(member);

        validateExpenseDate(request.getDate(), period);

        validateAmount(request.getAmount());

        expense.setPeriod(period);
        expense.setMember(member);
        expense.setDate(request.getDate());
        expense.setAmount(request.getAmount());
        expense.setRemark(
                request.getRemark() == null
                        ? null
                        : request.getRemark().trim()
        );

        return mapToResponse(
                bazarExpenseRepository.save(expense)
        );
    }

    // Delete bazar expense
    public void deleteBazarExpense(Long id) {

        BazarExpense expense = findBazarExpenseById(id);

        bazarExpenseRepository.delete(expense);
    }

    // Validate expense relations
    private void validateExpenseRelations(
            MealGroup mealGroup, Period period, Member member) {

        if (!period.getMealGroup().getId().equals(mealGroup.getId())) {

            throw new BadRequestException(
                    "Period does not belong to this meal group."
            );
        }

        if (!member.getMealGroup().getId().equals(mealGroup.getId())) {

            throw new BadRequestException(
                    "Member does not belong to this meal group."
            );
        }
    }

    // Validate active period
    private void validateActivePeriod(Period period) {

        if (!"active".equalsIgnoreCase(period.getStatus())) {

            throw new BusinessRuleException(
                    "Expenses are not allowed for a closed or inactive period."
            );
        }
    }

    // Validate active member
    private void validateActiveMember(Member member) {

        if (!Boolean.TRUE.equals(member.getIsActive())) {

            throw new BusinessRuleException(
                    "Inactive members cannot create bazar expenses."
            );
        }
    }

    // Validate expense date
    private void validateExpenseDate(LocalDate date, Period period) {

        if (date.isBefore(period.getStartDate())
                || date.isAfter(period.getEndDate())) {

            throw new BadRequestException(
                    "Expense date must be within the period date range."
            );
        }
    }

    // Validate amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Expense amount must be greater than zero."
            );
        }
    }

    // Find meal group
    private MealGroup findMealGroupById(Long id) {

        return mealGroupRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meal group not found with ID: " + id
                        )
                );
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

    // Find bazar expense
    private BazarExpense findBazarExpenseById(Long id) {

        return bazarExpenseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Bazar expense not found with ID: " + id
                        )
                );
    }

    // Entity to Response DTO
    private BazarExpenseResponse mapToResponse(
            BazarExpense expense) {

        return BazarExpenseResponse.builder()
                .id(expense.getId())
                .mealGroupId(expense.getMealGroup().getId())
                .periodId(expense.getPeriod().getId())
                .periodName(expense.getPeriod().getName())
                .memberId(expense.getMember().getId())
                .memberName(expense.getMember().getName())
                .date(expense.getDate())
                .amount(expense.getAmount())
                .remark(expense.getRemark())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

}

