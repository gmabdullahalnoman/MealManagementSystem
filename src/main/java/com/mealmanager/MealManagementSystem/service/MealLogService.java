package com.mealmanager.MealManagementSystem.service;


import com.mealmanager.MealManagementSystem.dto.MealLogRequest;
import com.mealmanager.MealManagementSystem.dto.MealLogResponse;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.MealLog;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.BusinessRuleException;
import com.mealmanager.MealManagementSystem.exception.DuplicateResourceException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import com.mealmanager.MealManagementSystem.repository.MealLogRepository;
import com.mealmanager.MealManagementSystem.repository.MemberRepository;
import com.mealmanager.MealManagementSystem.repository.PeriodRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MealLogService {

    private final MealLogRepository mealLogRepository;
    private final MealGroupRepository mealGroupRepository;
    private final PeriodRepository periodRepository;
    private final MemberRepository memberRepository;

    // Add meal log
    public MealLogResponse addMealLog(MealLogRequest request) {

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateMealLogRelations(mealGroup, period, member);

        validateActivePeriod(period);

        validateActiveMember(member);

        validateMealDate(request.getDate(), period);

        validateMealCount(request.getMealCount());

        checkDuplicateMealLog(
                request.getPeriodId(),
                request.getMemberId(),
                request.getDate()
        );

        MealLog mealLog = new MealLog();

        mealLog.setMealGroup(mealGroup);
        mealLog.setPeriod(period);
        mealLog.setMember(member);
        mealLog.setDate(request.getDate());
        mealLog.setMealCount(request.getMealCount());

        return mapToResponse(mealLogRepository.save(mealLog));
    }

    // Get all meal logs of a member
    @Transactional(readOnly = true)
    public List<MealLogResponse> getMealLogsByMember(Long memberId) {

        findMemberById(memberId);

        return mealLogRepository.findByMember_Id(memberId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all meal logs of a period
    @Transactional(readOnly = true)
    public List<MealLogResponse> getMealLogsByPeriod(Long periodId) {

        findPeriodById(periodId);

        return mealLogRepository.findByPeriod_Id(periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MealLogResponse> getMealLogsByGroup(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return mealLogRepository.findByPeriod_MealGroup_Id(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get meal logs of a member within a period
    @Transactional(readOnly = true)
    public List<MealLogResponse> getMealLogsByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        return mealLogRepository
                .findByMember_IdAndPeriod_Id(memberId, periodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get meal logs by date within a period
    @Transactional(readOnly = true)
    public List<MealLogResponse> getMealLogsByDate(
            Long periodId, LocalDate date) {

        findPeriodById(periodId);

        return mealLogRepository.findByPeriod_IdAndDate(periodId, date)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get meal log by ID
    @Transactional(readOnly = true)
    public MealLogResponse getMealLogById(Long id) {

        MealLog mealLog = findMealLogById(id);

        return mapToResponse(mealLog);
    }

    // Get total meals of a member within a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalMealByMemberAndPeriod(
            Long memberId, Long periodId) {

        findMemberById(memberId);
        findPeriodById(periodId);

        BigDecimal total = mealLogRepository
                .getTotalMealByMemberAndPeriod(memberId, periodId);

        return total == null ? BigDecimal.ZERO : total;
    }

    // Get total meals of a period
    @Transactional(readOnly = true)
    public BigDecimal getTotalMealByPeriod(Long periodId) {

        findPeriodById(periodId);

        BigDecimal total = mealLogRepository.getTotalMealByPeriod(periodId);

        return total == null ? BigDecimal.ZERO : total;
    }

    // Update meal log
    public MealLogResponse updateMealLog(
            Long id, MealLogRequest request) {

        MealLog mealLog = findMealLogById(id);

        if (!mealLog.getMealGroup().getId()
                .equals(request.getMealGroupId())) {

            throw new BadRequestException(
                    "Meal log cannot be reassigned to another meal group."
            );
        }

        Period period = findPeriodById(request.getPeriodId());

        Member member = findMemberById(request.getMemberId());

        validateMealLogRelations(
                mealLog.getMealGroup(), period, member
        );

        validateActivePeriod(period);

        validateActiveMember(member);

        validateMealDate(request.getDate(), period);

        validateMealCount(request.getMealCount());

        checkDuplicateMealLogExcludingId(
                request.getPeriodId(),
                request.getMemberId(),
                request.getDate(),
                id
        );

        mealLog.setPeriod(period);
        mealLog.setMember(member);
        mealLog.setDate(request.getDate());
        mealLog.setMealCount(request.getMealCount());

        return mapToResponse(mealLogRepository.save(mealLog));
    }

    // Delete meal log
    public void deleteMealLog(Long id) {

        MealLog mealLog = findMealLogById(id);

        mealLogRepository.delete(mealLog);
    }

    // Validate meal log relations
    private void validateMealLogRelations(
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
                    "Meal logs are not allowed for a closed or inactive period."
            );
        }
    }

    // Validate active member
    private void validateActiveMember(Member member) {

        if (!Boolean.TRUE.equals(member.getIsActive())) {

            throw new BusinessRuleException(
                    "Inactive members cannot receive meal logs."
            );
        }
    }

    // Validate meal date
    private void validateMealDate(LocalDate date, Period period) {

        if (date.isBefore(period.getStartDate())
                || date.isAfter(period.getEndDate())) {

            throw new BadRequestException(
                    "Meal date must be within the period date range."
            );
        }
    }

    // Validate meal count
    private void validateMealCount(BigDecimal mealCount) {

        if (mealCount == null
                || mealCount.compareTo(BigDecimal.ZERO) < 0) {

            throw new BadRequestException(
                    "Meal count cannot be null or negative."
            );
        }

        BigDecimal normalized = mealCount.stripTrailingZeros();

        int integerDigits = Math.max(
                normalized.precision() - normalized.scale(), 0
        );

        if (integerDigits > 4 || normalized.scale() > 2) {

            throw new BadRequestException(
                    "Meal count must have at most 4 integer digits and 2 decimal places."
            );
        }
    }

    // Check duplicate meal log
    private void checkDuplicateMealLog(
            Long periodId, Long memberId, LocalDate date) {

        if (mealLogRepository
                .findByPeriod_IdAndMember_IdAndDate(
                        periodId, memberId, date
                ).isPresent()) {

            throw new DuplicateResourceException(
                    "Meal log already exists for this member on this date."
            );
        }
    }

    /*
     * .isEmpty() throwing exception as duplicate though there is no meallog record.
     * {
     * "status": 409,
     * "error": "Conflict",
     * "message": "Meal log already exists for this member on this date.",
     * "timestamp": "2026-12-22T09:26:48.5465688",
     * "path": "/api/v1/meal-logs"
     * }
     * * We updated that with .isPresent()
     */

    // Check duplicate meal log excluding current record
    private void checkDuplicateMealLogExcludingId(
            Long periodId, Long memberId, LocalDate date, Long id) {

        Optional<MealLog> existingMealLog =
                mealLogRepository.findByPeriod_IdAndMember_IdAndDate(
                        periodId, memberId, date
                );

        if (existingMealLog.isPresent()
                && !existingMealLog.get().getId().equals(id)) {

            throw new DuplicateResourceException(
                    "Meal log already exists for this member on this date."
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

    // Find meal log
    private MealLog findMealLogById(Long id) {

        return mealLogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meal log not found with ID: " + id
                        )
                );
    }

    // Entity to Response DTO
    private MealLogResponse mapToResponse(MealLog mealLog) {

        return MealLogResponse.builder()
                .id(mealLog.getId())
                .mealGroupId(mealLog.getMealGroup().getId())
                .periodId(mealLog.getPeriod().getId())
                .periodName(mealLog.getPeriod().getName())
                .memberId(mealLog.getMember().getId())
                .memberName(mealLog.getMember().getName())
                .date(mealLog.getDate())
                .mealCount(mealLog.getMealCount())
                .createdAt(mealLog.getCreatedAt())
                .build();
    }

}

