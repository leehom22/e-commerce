package com.ecommerce.shopee.user.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.user.address.service.AddressService;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;

@Tag(name = "Addresses", description = "Endpoints for managing user addresses")
@RestController
@RequestMapping("/api/public/users/{userId}/addresses")
@org.springframework.security.access.prepost.PreAuthorize("#userId == authentication.principal.id")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Get all addresses
    @Operation(summary = "Get all addresses", description = "Retrieves a list of all addresses for a user")
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            @PathVariable Long userId) {
        List<AddressResponse> addresses = addressService.getAllAddresses(userId);

        return ResponseEntity.ok(addresses);
    }

    // Get specific address
    @Operation(summary = "Get address by ID", description = "Retrieves an address by its ID")
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddressById(
            @PathVariable Long userId,
            @PathVariable Long addressId) {
        AddressResponse address = addressService.getAddressById(userId, addressId);

        return ResponseEntity.ok(address);
    }

    // Add address
    @Operation(summary = "Add a new address", description = "Adds a new address for a user")
    @PostMapping("/add")
    public ResponseEntity<AddressResponse> addAddress(
            @PathVariable Long userId,
            @RequestBody UpdateAddressRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        Long targetUserId = currentUser != null ? currentUser.getId() : userId;
        AddressResponse address = addressService.addAddress(targetUserId, request);

        return ResponseEntity.ok(address);
    }

    // Update address
    @Operation(summary = "Update an address", description = "Updates an existing address for a user")
    @PatchMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @RequestBody UpdateAddressRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        Long targetUserId = currentUser != null ? currentUser.getId() : userId;
        AddressResponse address = addressService.updateAddress(targetUserId, addressId, request);

        return ResponseEntity.ok(address);
    }

    // Set default address
    @Operation(summary = "Set default address", description = "Sets a specific address as the default for a user")
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @AuthenticationPrincipal UserAccount currentUser) {
        Long targetUserId = currentUser != null ? currentUser.getId() : userId;
        AddressResponse address = addressService.setDefaultAddress(targetUserId, addressId);

        return ResponseEntity.ok(address);
    }

    // Delete address
    @Operation(summary = "Delete an address", description = "Deletes an existing address for a user")
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @AuthenticationPrincipal UserAccount currentUser) {
        Long targetUserId = currentUser != null ? currentUser.getId() : userId;
        addressService.deleteAddress(targetUserId, addressId);

        return ResponseEntity.noContent().build();
    }

}
