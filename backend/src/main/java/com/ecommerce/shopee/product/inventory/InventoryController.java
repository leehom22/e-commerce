package com.ecommerce.shopee.product.inventory;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.product.inventory.dto.CreateInventoryRequest;
import com.ecommerce.shopee.product.inventory.dto.InventoryResponse;
import com.ecommerce.shopee.product.inventory.dto.UpdateInventoryRequest;
import com.ecommerce.shopee.product.inventory.service.InventoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
@Tag(
    name = "Inventory",
    description = "Inventory management APIs"
)
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @PostMapping
    @Operation(
        summary = "Create a new inventory record",
        description = "Creates an inventory record for a product variant."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Inventory created successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid inventory data"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Product variant not found"
        )
    })
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<InventoryResponse> createInventory(
        @Valid @RequestBody CreateInventoryRequest request,
        @AuthenticationPrincipal UserAccount currentUser
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(inventoryService.createInventory(request));
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @GetMapping
    @Operation(
        summary = "Get all inventory records",
        description = "Returns all inventory records."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Inventory records retrieved successfully"
    )
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {

        return ResponseEntity.ok(
            inventoryService.getAllInventory()
        );
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    @GetMapping("/{id}")
    @Operation(
        summary = "Get an inventory record by ID",
        description = "Returns an inventory record using its unique ID."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Inventory record found"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Inventory record not found"
        )
    })
    public ResponseEntity<InventoryResponse> getInventoryById(

        @Parameter(
            description = "Unique inventory ID",
            example = "1",
            required = true
        )
        @PathVariable Long id

    ) {

        return ResponseEntity.ok(
            inventoryService.getInventoryById(id)
        );
    }


    // =========================================================
    // GET BY VARIANT ID
    // =========================================================

    @GetMapping("/variant/{variantId}")
    @Operation(
        summary = "Get inventory by variant ID",
        description = "Returns the inventory record associated with a product variant."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Inventory record found"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Inventory record not found"
        )
    })
    public ResponseEntity<InventoryResponse> getInventoryByVariantId(

        @Parameter(
            description = "Product variant ID",
            example = "1",
            required = true
        )
        @PathVariable Long variantId

    ) {

        return ResponseEntity.ok(
            inventoryService.getInventoryByVariantId(variantId)
        );
    }


    // =========================================================
    // UPDATE
    // =========================================================

    @PutMapping("/{id}")
    @Operation(
        summary = "Update an inventory record",
        description = "Updates an existing inventory record."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Inventory updated successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid inventory data"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Inventory or product variant not found"
        )
    })
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<InventoryResponse> updateInventory(

        @Parameter(
            description = "Unique inventory ID",
            example = "1",
            required = true
        )
        @PathVariable Long id,

        @Valid @RequestBody UpdateInventoryRequest request,

        @AuthenticationPrincipal UserAccount currentUser

    ) {

        return ResponseEntity.ok(
            inventoryService.updateInventory(id, request)
        );
    }


    // =========================================================
    // DELETE
    // =========================================================

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete an inventory record",
        description = "Deletes an existing inventory record."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Inventory deleted successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Inventory record not found"
        )
    })
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Void> deleteInventory(

        @Parameter(
            description = "Unique inventory ID",
            example = "1",
            required = true
        )
        @PathVariable Long id,

        @AuthenticationPrincipal UserAccount currentUser

    ) {

        inventoryService.deleteInventory(id);

        return ResponseEntity.noContent().build();
    }
}