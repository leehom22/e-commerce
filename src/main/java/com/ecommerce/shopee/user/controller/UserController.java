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

@RestController
@RequestMapping("/api/public/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    // Get users with a specific id
    @GetMapping("/{userId}/profile")
    public ResponseEntity<UserResponse> getUsersById(@PathVariable Long userId) {

        UserResponse users = userService.getUserById(userId);

        return ResponseEntity.ok(users);
    }

    // Create user account + user profile
    @PostMapping
    public ResponseEntity<String> createUser(
            @RequestBody CreateUserRequest request) {
        
        userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User created successfully");
    }

    // Delete user account + user profile
    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId) {

        String status = userService.deleteUser(userId);

        return ResponseEntity.ok(status);
    }

    // Update user account
    @PatchMapping("/{userId}/account")
    public ResponseEntity<UserResponse> updateUserAccount(
            @RequestBody UpdateUserAccountRequest request,
            @PathVariable Long userId) {

        UserResponse updatedUser =
                userService.updateUserAccount(
                        request,
                        userId
                );

        return ResponseEntity.ok(updatedUser);
    }

    // Update user profile
    @PatchMapping("/{userId}/profile")
    public ResponseEntity<UserResponse> updateUserProfile(
            @RequestBody UpdateUserProfileRequest request,
            @PathVariable Long userId) {

        UserResponse updatedProfile =
                userService.updateUserProfile(
                        request,
                        userId
                );

        return ResponseEntity.ok(updatedProfile);
    }
}
