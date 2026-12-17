package com.mealmanager.MealManagementSystem.repository;

import com.mealmanager.MealManagementSystem.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Find all members of a meal group
    List<Member> findByMealGroup_Id(Long mealGroupId);

    // Find active members of a meal group
    List<Member> findByMealGroup_IdAndIsActiveTrue(Long mealGroupId);

    // Find member by email within a meal group
    Optional<Member> findByMealGroup_IdAndEmail(Long mealGroupId, String email);

    // Check duplicate email within a meal group
    boolean existsByMealGroup_IdAndEmail(Long mealGroupId, String email);

    // Count active members in a meal group
    long countByMealGroup_IdAndIsActiveTrue(Long mealGroupId);

    boolean existsByMealGroup_IdAndEmailAndIdNot(Long mealGroupId, String s, Long memberId);
}
