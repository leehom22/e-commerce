package com.ecommerce.shopee.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.auth.dto.LoginRequest;
import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.dto.RegisterRequest;
import com.ecommerce.shopee.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Authentication", description = "Endpoints for user authentication and registration")
@RestController
@RequestMapping("/api/public/auth")
@AllArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AuthController {
     private final AuthService authService;

     @Operation(summary = "Register a new user", description = "Creates a new user account")
     @PostMapping("/register")
     public ResponseEntity<Void> register(
               @RequestBody RegisterRequest request) {
          authService.register(request);

          return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .build();
     }

     @Operation(summary = "Login a user", description = "Authenticates a user and returns a JWT token")
     @PostMapping("/login")
     public ResponseEntity<LoginResponse> login(
               @RequestBody LoginRequest request) {
          LoginResponse response = authService.login(request);

          return ResponseEntity.ok(response);
     }

     // REFRESH ACCESS TOKEN
     @Operation(summary = "Refresh access token", description = "Refreshes the access token using a valid refresh token")
     @PostMapping("/refresh")
     public ResponseEntity<LoginResponse> refresh(
               @RequestBody RefreshTokenRequest request) {
          LoginResponse response = authService.refreshAccessToken(request);

          return ResponseEntity.ok(response);
     }

     @Operation(summary = "Log out a session", description = "Revokes the refresh token for the current session")
     @PostMapping("/logout")
     public ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest request) {
          authService.logout(request);
          return ResponseEntity.noContent().build();
     }

}
