package com.ecommerce.shopee.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserAccountRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserProfileRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.service.UserService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Users", description = "Endpoints for managing user accounts and profiles")
@RestController
@RequestMapping("/api/public/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @Operation(summary = "Get all users", description = "Retrieves a list of all users")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    // Get users with a specific id
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their ID")
    @GetMapping("/{userId}/profile")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public ResponseEntity<UserResponse> getUsersById(@PathVariable Long userId) {

        UserResponse users = userService.getUserById(userId);

        return ResponseEntity.ok(users);
    }

    // Get current logged-in user profile
    @Operation(summary = "Get current user profile", description = "Retrieves the profile of the authenticated user")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUserProfile(
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.ok(userService.getUserById(currentUser.getId()));
    }

    // Create user account + user profile
    @Operation(summary = "Create a new user", description = "Creates a new user account and profile")
    @PostMapping
    public ResponseEntity<String> createUser(
            @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        
        userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User created successfully");
    }

    // Delete user account + user profile
    @Operation(summary = "Delete a user", description = "Deletes a user account and profile by their ID")
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserAccount currentUser) {

        String status = userService.deleteUser(userId);

        return ResponseEntity.ok(status);
    }

    // Update user account
    @Operation(summary = "Update user account", description = "Updates the account information of a user")
    @PatchMapping("/{userId}/account")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public ResponseEntity<UserResponse> updateUserAccount(
            @RequestBody UpdateUserAccountRequest request,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserAccount currentUser) {

        UserResponse updatedUser =
                userService.updateUserAccount(
                        request,
                        userId
                );

        return ResponseEntity.ok(updatedUser);
    }

    // Update user profile
    @Operation(summary = "Update user profile", description = "Updates the profile information of a user")
    @PatchMapping("/{userId}/profile")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public ResponseEntity<UserResponse> updateUserProfile(
            @RequestBody UpdateUserProfileRequest request,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserAccount currentUser) {

        UserResponse updatedProfile =
                userService.updateUserProfile(
                        request,
                        userId
                );

        return ResponseEntity.ok(updatedProfile);
    }
}
