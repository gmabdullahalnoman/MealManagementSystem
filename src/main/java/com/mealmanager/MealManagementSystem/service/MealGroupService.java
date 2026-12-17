package com.mealmanager.MealManagementSystem.service;

import com.mealmanager.MealManagementSystem.dto.MealGroupRequest;
import com.mealmanager.MealManagementSystem.dto.MealGroupResponse;
import com.mealmanager.MealManagementSystem.entity.MealGroup;
import com.mealmanager.MealManagementSystem.exception.ResourceNotFoundException;
import com.mealmanager.MealManagementSystem.repository.MealGroupRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MealGroupService {

    private final MealGroupRepository mealGroupRepository;

    // Create meal group
    public MealGroupResponse createGroup(MealGroupRequest request) {

        MealGroup mealGroup = new MealGroup();

        mealGroup.setName(request.getName().trim());
        mealGroup.setLocation(request.getLocation() != null ? request.getLocation().trim() : null);
        mealGroup.setInviteCode(generateUniqueInviteCode());

        MealGroup savedGroup = mealGroupRepository.save(mealGroup);

        return mapToResponse(savedGroup);
    }

    // Get meal group by ID
    @Transactional(readOnly = true)
    public MealGroupResponse getGroupById(Long id) {

        MealGroup mealGroup = findGroupById(id);

        return mapToResponse(mealGroup);
    }

    // Get meal group by InviteCode
    @Transactional(readOnly = true)
    public MealGroupResponse getGroupByInviteCode(String inviteCode) {

        MealGroup mealGroup = mealGroupRepository
                .findByInviteCode(inviteCode.trim().toUpperCase())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meal group not found with invite code: " + inviteCode
                        )
                );

        return mapToResponse(mealGroup);
    }

    // Get all meal groups
    @Transactional(readOnly = true)
    public List<MealGroupResponse> getAllGroups() {

        return mealGroupRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update meal group
    public MealGroupResponse updateGroup(Long id, MealGroupRequest request) {

        MealGroup mealGroup = findGroupById(id);

        mealGroup.setName(request.getName().trim());
        mealGroup.setLocation(request.getLocation() != null ? request.getLocation().trim() : null);

        MealGroup updatedGroup = mealGroupRepository.save(mealGroup);

        return mapToResponse(updatedGroup);
    }

    // Delete meal group
    public void deleteGroup(Long id) {

        MealGroup mealGroup = findGroupById(id);

        mealGroupRepository.delete(mealGroup);
    }

    // Find meal group or throw exception
    private MealGroup findGroupById(Long id) {

        return mealGroupRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meal group not found with ID: " + id
                        )
                );
    }

    // Generate unique invite code
    private String generateUniqueInviteCode() {

        String inviteCode;

        do {
            inviteCode = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase();

        } while (mealGroupRepository.existsByInviteCode(inviteCode));

        return inviteCode;
    }

    // Entity to Response DTO
    private MealGroupResponse mapToResponse(MealGroup mealGroup) {

        return MealGroupResponse.builder()
                .id(mealGroup.getId())
                .name(mealGroup.getName())
                .location(mealGroup.getLocation())
                .inviteCode(mealGroup.getInviteCode())
                .createdAt(mealGroup.getCreatedAt())
                .updatedAt(mealGroup.getUpdatedAt())
                .build();
    }
}
