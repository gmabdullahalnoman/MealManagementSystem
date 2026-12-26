package com.mealmanager.MealManagementSystem.service;

import com.mealmanager.MealManagementSystem.dto.PeriodRequest;
import com.mealmanager.MealManagementSystem.dto.PeriodResponse;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.Period;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.DuplicateResourceException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import com.mealmanager.MealManagementSystem.repository.PeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PeriodService {

    private final PeriodRepository periodRepository;
    private final MealGroupRepository mealGroupRepository;
    private final PeriodSummaryService periodSummaryService;

    // Create period
    public PeriodResponse createPeriod(PeriodRequest request) {

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());

        validatePeriodDates(request.getStartDate(), request.getEndDate());

        checkDuplicateName(
                request.getMealGroupId(),
                request.getName(),
                null
        );

        String status = request.getStatus() == null
                || request.getStatus().isBlank()
                ? "active"
                : request.getStatus().trim().toLowerCase();

        validateStatus(status);

        if ("active".equals(status)) {
            closeExistingActivePeriod(request.getMealGroupId());
        }

        Period period = new Period();

        period.setMealGroup(mealGroup);
        period.setName(request.getName().trim());
        period.setStartDate(request.getStartDate());
        period.setEndDate(request.getEndDate());
        period.setStatus(status);

        return mapToResponse(periodRepository.save(period));
    }

    // Get period by ID
    @Transactional(readOnly = true)
    public PeriodResponse getPeriodById(Long id) {

        return mapToResponse(findPeriodById(id));
    }

    // Get all periods of a meal group
    @Transactional(readOnly = true)
    public List<PeriodResponse> getPeriodsByGroup(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return periodRepository.findByMealGroup_Id(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get active period of a meal group
    @Transactional(readOnly = true)
    public PeriodResponse getActivePeriod(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        Period period = periodRepository
                .findByMealGroup_IdAndStatus(mealGroupId, "active")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No active period found for meal group ID: " + mealGroupId
                        )
                );

        return mapToResponse(period);
    }

    // Update period
    public PeriodResponse updatePeriod(Long id, PeriodRequest request) {

        Period period = findPeriodById(id);

        if (!period.getMealGroup().getId().equals(request.getMealGroupId())) {
            throw new BadRequestException(
                    "Period cannot be reassigned to another meal group."
            );
        }

        validatePeriodDates(request.getStartDate(), request.getEndDate());

        checkDuplicateName(
                request.getMealGroupId(),
                request.getName(),
                id
        );

        String status = request.getStatus() == null
                || request.getStatus().isBlank()
                ? period.getStatus()
                : request.getStatus().trim().toLowerCase();

        validateStatus(status);

        if ("active".equals(status)) {
            closeExistingActivePeriod(request.getMealGroupId(), id);
        }

        period.setName(request.getName().trim());
        period.setStartDate(request.getStartDate());
        period.setEndDate(request.getEndDate());
        period.setStatus(status);

        return mapToResponse(periodRepository.save(period));
    }

    // Close active period
    @Transactional
    public PeriodResponse closePeriod(Long id) {

        Period period = findPeriodById(id);

        if (!"active".equals(period.getStatus())) {
            throw new BadRequestException(
                    "Only active periods can be closed."
            );
        }

        periodSummaryService.saveFinalPeriodSummary(period);

        period.setStatus("completed");

        return mapToResponse(periodRepository.save(period));
    }

    // Delete period
    public void deletePeriod(Long id) {

        Period period = findPeriodById(id);

        periodRepository.delete(period);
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

    // Validate dates
    private void validatePeriodDates(LocalDate startDate, LocalDate endDate) {

        if (endDate.isBefore(startDate)) {
            throw new BadRequestException(
                    "Period end date cannot be before start date."
            );
        }
    }

    // Validate status
    private void validateStatus(String status) {

        if (!List.of("active", "completed", "upcoming").contains(status)) {
            throw new BadRequestException(
                    "Invalid period status: " + status
            );
        }
    }

    // Check duplicate name
    private void checkDuplicateName(Long mealGroupId, String name, Long periodId) {

        boolean exists;

        if (periodId == null) {
            exists = periodRepository
                    .existsByMealGroup_IdAndName(mealGroupId, name.trim());
        } else {
            exists = periodRepository
                    .existsByMealGroup_IdAndNameAndIdNot(
                            mealGroupId, name.trim(), periodId);
        }

        if (exists) {
            throw new DuplicateResourceException(
                    "Period name already exists in this meal group: " + name
            );
        }
    }

    // Close existing active period
    private void closeExistingActivePeriod(Long mealGroupId) {

        closeExistingActivePeriod(mealGroupId, null);
    }

    private void closeExistingActivePeriod(Long mealGroupId, Long excludedPeriodId) {

        periodRepository.findByMealGroup_IdAndStatus(mealGroupId, "active")
                .ifPresent(activePeriod -> {

                    if (!activePeriod.getId().equals(excludedPeriodId)) {
                        activePeriod.setStatus("completed");
                        periodRepository.save(activePeriod);
                    }
                });
    }

    // Activate closed period
    public PeriodResponse activatePeriod(Long id) {

        Period period = findPeriodById(id);

        if ("active".equalsIgnoreCase(period.getStatus())) {
            throw new BadRequestException(
                    "Period is already active."
            );
        }

        closeExistingActivePeriod(
                period.getMealGroup().getId(),
                id
        );

        period.setStatus("active");

        return mapToResponse(periodRepository.save(period));
    }

    // Entity to Response DTO
    private PeriodResponse mapToResponse(Period period) {

        return PeriodResponse.builder()
                .id(period.getId())
                .mealGroupId(period.getMealGroup().getId())
                .mealGroupName(period.getMealGroup().getName())
                .name(period.getName())
                .startDate(period.getStartDate())
                .endDate(period.getEndDate())
                .status(period.getStatus())
                .createdAt(period.getCreatedAt())
                .updatedAt(period.getUpdatedAt())
                .build();
    }
}
