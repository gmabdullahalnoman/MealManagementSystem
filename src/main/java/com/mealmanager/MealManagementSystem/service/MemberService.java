package com.mealmanager.MealManagementSystem.service;

import com.mealmanager.MealManagementSystem.dto.MemberRequest;
import com.mealmanager.MealManagementSystem.dto.MemberResponse;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.entity.Member;
import com.mealmanager.MealManagementSystem.exception.BadRequestException;
import com.mealmanager.MealManagementSystem.exception.DuplicateResourceException;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import com.mealmanager.MealManagementSystem.repository.MemberRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final MealGroupRepository mealGroupRepository;

    // Add member
    public MemberResponse addMember(MemberRequest request) {
        return createMember(request, "MEMBER");
    }

    // Add group creator as ADMIN
    public MemberResponse addCreatorMember(MemberRequest request) {
        return createMember(request, "ADMIN");
    }

    private MemberResponse createMember(MemberRequest request, String defaultRole) {

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());

        checkDuplicateEmail(request.getMealGroupId(), request.getEmail());

        Member member = new Member();

        member.setMealGroup(mealGroup);
        member.setName(request.getName().trim());
        member.setEmail(normalizeEmail(request.getEmail()));
        member.setRole(
                request.getRole() == null || request.getRole().isBlank()
                        ? defaultRole
                        : request.getRole().trim().toUpperCase()
        );
        member.setIsActive(
                request.getIsActive() == null
                        ? true
                        : request.getIsActive()
        );

        return mapToResponse(memberRepository.save(member));
    }

    // Get all members of a group
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembersByGroup(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return memberRepository.findByMealGroup_Id(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get active members of a group
    @Transactional(readOnly = true)
    public List<MemberResponse> getActiveMembersByGroup(Long mealGroupId) {

        findMealGroupById(mealGroupId);

        return memberRepository.findByMealGroup_IdAndIsActiveTrue(mealGroupId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {

        Member member = findMemberById(id);

        return mapToResponse(member);
    }

    // Update member
    public MemberResponse updateMember(Long id, MemberRequest request) {

        Member member = findMemberById(id);

        MealGroup mealGroup = findMealGroupById(request.getMealGroupId());
        if (!member.getMealGroup().getId().equals(request.getMealGroupId())) {
            throw new BadRequestException(
                    "Member cannot be reassigned to another meal group."
            );
        }

        checkDuplicateEmailExcludingMember(
                request.getMealGroupId(),
                request.getEmail(),
                id
        );
        member.setName(request.getName().trim());
        member.setEmail(normalizeEmail(request.getEmail()));

        if (request.getRole() != null && !request.getRole().isBlank()) {
            member.setRole(request.getRole().trim().toUpperCase());
        }

        if (request.getIsActive() != null) {
            member.setIsActive(request.getIsActive());
        }

        return mapToResponse(memberRepository.save(member));
    }

    // Deactivate member
    public MemberResponse deactivateMember(Long id) {

        Member member = findMemberById(id);

        member.setIsActive(false);

        return mapToResponse(memberRepository.save(member));
    }

    // Delete member permanently
    public void deleteMember(Long id) {

        Member member = findMemberById(id);

        memberRepository.delete(member);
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

    // Find member
    private Member findMemberById(Long id) {

        return memberRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Member not found with ID: " + id
                        )
                );
    }

    // Check duplicate email when adding
    private void checkDuplicateEmail(Long mealGroupId, String email) {

        if (email != null && !email.isBlank()
                && memberRepository.existsByMealGroup_IdAndEmail(
                mealGroupId, normalizeEmail(email))) {

            throw new DuplicateResourceException(
                    "Email already exists in this meal group: " + email
            );
        }
    }

    public MemberResponse activateMember(Long id) {

        Member member = findMemberById(id);

        member.setIsActive(true);

        return mapToResponse(memberRepository.save(member));
    }

    // Check duplicate email when updating
    private void checkDuplicateEmailExcludingMember(
            Long mealGroupId, String email, Long memberId) {

        if (email != null && !email.isBlank()
                && memberRepository.existsByMealGroup_IdAndEmailAndIdNot(
                mealGroupId, normalizeEmail(email), memberId)) {

            throw new DuplicateResourceException(
                    "Email already exists in this meal group: " + email
            );
        }
    }

    // Normalize email
    private String normalizeEmail(String email) {
        return email == null || email.isBlank()
                ? null
                : email.trim().toLowerCase();
    }

    // Entity to Response DTO
    private MemberResponse mapToResponse(Member member) {

        return MemberResponse.builder()
                .id(member.getId())
                .mealGroupId(member.getMealGroup().getId())
                .mealGroupName(member.getMealGroup().getName())
                .name(member.getName())
                .email(member.getEmail())
                .role(member.getRole())
                .isActive(member.getIsActive())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }

}
