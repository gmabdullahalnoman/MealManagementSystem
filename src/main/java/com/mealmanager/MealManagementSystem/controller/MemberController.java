
package com.mealmanager.MealManagementSystem.controller;

import com.mealmanager.MealManagementSystem.dto.MemberRequest;
import com.mealmanager.MealManagementSystem.dto.MemberResponse;
import com.mealmanager.MealManagementSystem.service.MemberService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // Add member
    @PostMapping
    public ResponseEntity<MemberResponse> addMember(
            @Valid @RequestBody MemberRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.addMember(request));
    }

    // Add creator member
    @PostMapping("/creator")
    public ResponseEntity<MemberResponse> addCreatorMember(
            @Valid @RequestBody MemberRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.addCreatorMember(request));
    }

    // Get all members of a group
    @GetMapping("/group/{mealGroupId}")
    public ResponseEntity<List<MemberResponse>> getMembersByGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                memberService.getMembersByGroup(mealGroupId));
    }

    // Get active members of a group
    @GetMapping("/group/{mealGroupId}/active")
    public ResponseEntity<List<MemberResponse>> getActiveMembersByGroup(
            @PathVariable @Positive Long mealGroupId) {

        return ResponseEntity.ok(
                memberService.getActiveMembersByGroup(mealGroupId));
    }

    // Get member by ID
    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getMemberById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(memberService.getMemberById(id));
    }

    // Update member
    @PutMapping("/{id}")
    public ResponseEntity<MemberResponse> updateMember(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MemberRequest request) {

        return ResponseEntity.ok(
                memberService.updateMember(id, request));
    }

    // Deactivate member
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<MemberResponse> deactivateMember(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                memberService.deactivateMember(id));
    }

    // Activate member
    @PatchMapping("/{id}/activate")
    public ResponseEntity<MemberResponse> activateMember(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(memberService.activateMember(id));
    }

    // Permanently delete member
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable @Positive Long id) {

        memberService.deleteMember(id);

        return ResponseEntity.noContent().build();
    }
}
