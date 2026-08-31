package com.ecommerce.shopee.user.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.service.UserService;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;

@RestController
@RequestMapping("/api/public/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserAccount>> getAllUsers() {

        List<UserAccount> users = userService.getAllUsers();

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
    public ResponseEntity<UserAccount> updateUserAccount(
            @RequestBody UserAccount userAccount,
            @PathVariable Long userId) {

        UserAccount updatedUser =
                userService.updateUserAccount(
                        userAccount,
                        userId
                );

        return ResponseEntity.ok(updatedUser);
    }

    // Update user profile
    @PatchMapping("/{userId}/profile")
    public ResponseEntity<UserProfile> updateUserProfile(
            @RequestBody UserProfile userProfile,
            @PathVariable Long userId) {

        UserProfile updatedProfile =
                userService.updateUserProfile(
                        userProfile,
                        userId
                );

        return ResponseEntity.ok(updatedProfile);
    }
}