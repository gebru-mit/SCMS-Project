package com.scms.foundation.user.controller;

import com.scms.foundation.user.dto.AdminRoleUpdateRequest;
import com.scms.foundation.user.dto.UpdateProfileRequest;
import com.scms.foundation.user.dto.UserProfileResponse;
import com.scms.foundation.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        UserProfileResponse profile = userService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        UserProfileResponse profile = userService.updateProfile(userId, request);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody AdminRoleUpdateRequest request) {
        UserProfileResponse profile = userService.updateRole(id, request);
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> disableUser(@PathVariable Long id) {
        UserProfileResponse profile = userService.setActive(id, false);
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> enableUser(@PathVariable Long id) {
        UserProfileResponse profile = userService.setActive(id, true);
        return ResponseEntity.ok(profile);
    }
}
