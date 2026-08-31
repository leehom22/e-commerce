package com.ecommerce.shopee.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.auth.dto.LoginRequest;
import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.dto.RegisterRequest;
import com.ecommerce.shopee.auth.service.AuthService;

import lombok.AllArgsConstructor;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/public/auth")
@AllArgsConstructor
public class AuthController {
     private final AuthService authService;

     @PostMapping("/register")
     public ResponseEntity<Void> register(
          @RequestBody RegisterRequest request
     ) {
          authService.register(request);
          
         return ResponseEntity
               .status(HttpStatus.CREATED)
               .build();
     }

     @PostMapping("/login")
     public ResponseEntity<LoginResponse> login(
          @RequestBody LoginRequest request
     ) {
         LoginResponse response = authService.login(request);

         return ResponseEntity.ok(response);
     }

     // REFRESH ACCESS TOKEN
     @PostMapping("/refresh")
     public ResponseEntity<LoginResponse> refresh(
          @RequestBody RefreshTokenRequest request
     ) {
         LoginResponse response = authService.refreshAccessToken(request);

         return ResponseEntity.ok(response);
     }
     
}
