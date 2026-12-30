package com.mealmanager.MealManagementSystem.service;


import com.mealmanager.MealManagementSystem.dto.DepositRequest;
import com.mealmanager.MealManagementSystem.dto.DepositResponse;
import com.mealmanager.MealManagementSystem.entity.Deposit;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.BusinessRuleException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.DepositRepository;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import com.mealmanager.MealManagementSystem.repository.MemberRepository;
import com.mealmanager.MealManagementSystem.repository.PeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepositService {

    private final DepositRepository depositRepository;
    private final MealGroupRepository mealGroupRepository;
    private final PeriodRepository periodRepository;
    private final MemberRepository memberRepository;

    // Add deposit
    public DepositResponse addDeposit(DepositRequest request) {

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateDepositRelations(mealGroup, period, member);

        validateDepositDate(request.getDate(), period);

        validateAmount(request.getAmount());

        Deposit deposit = new Deposit();

        deposit.setMealGroup(mealGroup);
        deposit.setPeriod(period);
        deposit.setMember(member);
        deposit.setDate(request.getDate());
        deposit.setAmount(request.getAmount());
        deposit.setRemark(
                request.getRemark() == null
                        ? ""
                        : request.getRemark().trim()
        );

        return mapToResponse(depositRepository.save(deposit));
    }

    // Get all deposits of a member
    @Transactional(readOnly = true)
    public List<DepositResponse> getDepositsByMember(Long memberId) {

        findMemberById(memberId);

        return depositRepository.findByMember_Id(memberId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all deposits of a period
    @Transactional(readOnly = true)
    public List<DepositResponse> getDepositsByPeriod(Long periodId) {

        findPeriodById(periodId);

        return depositRepository.findByPeriod_Id(periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all deposits of a meal group
    @Transactional(readOnly = true)
    public List<DepositResponse> getDepositsByMealGroup(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return depositRepository.findByMealGroup_Id(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get deposits of a member within a period
    @Transactional(readOnly = true)
    public List<DepositResponse> getDepositsByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        return depositRepository.findByMember_IdAndPeriod_Id(
                        memberId, periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get deposit by ID
    @Transactional(readOnly = true)
    public DepositResponse getDepositById(Long id) {

        Deposit deposit = findDepositById(id);

        return mapToResponse(deposit);
    }

    // Get total deposit of a member in a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalDepositByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        return depositRepository.getTotalDepositByMemberAndPeriod(
                memberId, periodId
        );
    }

    // Get total deposits of a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalDepositByPeriod(Long periodId) {

        findPeriodById(periodId);

        return depositRepository.getTotalDepositByPeriod(periodId);
    }

    // Update deposit
    public DepositResponse updateDeposit(Long id, DepositRequest request) {

        Deposit deposit = findDepositById(id);

        if (!deposit.getMealGroup().getId()
                .equals(request.getMealGroupId())) {

            throw new BadRequestException(
                    "Deposit cannot be reassigned to another meal group."
            );
        }

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateDepositRelations(deposit.getMealGroup(), period, member);
        validateActivePeriod(period);
        validateActiveMember(member);

        validateDepositDate(request.getDate(), period);

        validateAmount(request.getAmount());

        deposit.setPeriod(period);
        deposit.setMember(member);
        deposit.setDate(request.getDate());
        deposit.setAmount(request.getAmount());
        deposit.setRemark(request.getRemark() == null ? "" : request.getRemark().trim());

        return mapToResponse(depositRepository.save(deposit));
    }

    // Delete deposit permanently
    public void deleteDeposit(Long id) {

        Deposit deposit = findDepositById(id);

        depositRepository.delete(deposit);
    }

    // Validate deposit relations
    private void validateDepositRelations(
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

    // Validate deposit date
    private void validateDepositDate(LocalDate date, Period period) {

        if (date.isBefore(period.getStartDate())
                || date.isAfter(period.getEndDate())) {

            throw new BadRequestException(
                    "Deposit date must be within the period date range."
            );
        }
    }
    // Validate period status
    private void validateActivePeriod(Period period) {

        if (!"active".equalsIgnoreCase(period.getStatus())) {

            throw new BusinessRuleException(
                    "Deposits are not allowed for a closed or inactive period."
            );
        }
    }

    // Validate member status
    private void validateActiveMember(Member member) {

        if (!Boolean.TRUE.equals(member.getIsActive())) {

            throw new BusinessRuleException(
                    "Inactive members cannot receive deposits."
            );
        }
    }

    // Validate amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Deposit amount must be greater than zero."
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

    // Find deposit
    private Deposit findDepositById(Long id) {

        return depositRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Deposit not found with ID: " + id
                        )
                );
    }

    // Entity to Response DTO
    private DepositResponse mapToResponse(Deposit deposit) {

        return DepositResponse.builder()
                .id(deposit.getId())
                .mealGroupId(deposit.getMealGroup().getId())
                .periodId(deposit.getPeriod().getId())
                .periodName(deposit.getPeriod().getName())
                .memberId(deposit.getMember().getId())
                .memberName(deposit.getMember().getName())
                .date(deposit.getDate())
                .amount(deposit.getAmount())
                .remark(deposit.getRemark())
                .createdAt(deposit.getCreatedAt())
                .updatedAt(deposit.getUpdatedAt())
                .build();
    }

}