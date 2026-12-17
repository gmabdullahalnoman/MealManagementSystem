package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.Period;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PeriodRepository extends JpaRepository<Period, Long> {
    // Find all periods of a meal group
    List<Period> findByMealGroup_Id(Long mealGroupId);

    // Find periods by status
    Optional<Period> findByMealGroup_IdAndStatus(Long mealGroupId, String status);

    // Check whether a period name already exists in a group
    boolean existsByMealGroup_IdAndName(Long mealGroupId, String name);
    boolean existsByMealGroup_IdAndNameAndIdNot(Long mealGroupId, String name, Long id);
    Optional<Period> findByMealGroup_IdAndName(Long mealGroupId, String name);

    Optional<Period> findByIdAndMealGroup_Id(Long id, Long mealGroupId);
    Optional<Period> findFirstByMealGroup_IdAndStatus(Long mealGroupId, String status);
}
