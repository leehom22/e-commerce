package com.ecommerce.shopee.shopping.cart;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.shopping.cart.dto.CartResponse;
import com.ecommerce.shopee.shopping.cart.service.CartService;
import com.ecommerce.shopee.user.userAccount.UserAccount;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping("/api/carts")
@Tag(
    name = "Shopping Cart",
    description = "Shopping cart management APIs"
)
public class CartController {
    
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping 
    @Operation(
        summary = "Create a cart",
        description = "Create a shopping cart for the current user"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Cart created successfully"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "User already has a cart"
        )
    })
    public ResponseEntity<CartResponse> createCart(
            @AuthenticationPrincipal UserAccount currentUser) {

        CartResponse response = cartService.createCart(currentUser.getEmail());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/me")
    @Operation(
        summary = "Get current user's cart",
        description = "Retrieves the shopping cart of the authenticated user"
    )
    public ResponseEntity<CartResponse> getMyCart(
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.ok(
            cartService.getCartByUserId(currentUser.getId())
        );
    }

    @GetMapping("/{cartId}")
    @Operation(
        summary = "Get cart by ID",
        description = "Retrieves a shopping cart using its ID"
    )
    public ResponseEntity<CartResponse> getCartId(
        @Parameter(
            description = "Cart ID",
            example = "1"
        )
        @PathVariable Long cartId
    ) {
        return ResponseEntity.ok(
            cartService.getCartById(cartId)
        );
    }

    @DeleteMapping("/{cartId}")
    @Operation(
        summary = "Delete a cart",
        description = "Deletes a shopping cart"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Cart deleted successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Cart not found"
        )
    })
    public ResponseEntity<Void> deleteCart(
            @PathVariable Long cartId,
            @AuthenticationPrincipal UserAccount currentUser) {

        cartService.deleteCart(cartId);

        return ResponseEntity.noContent().build();
    }
    
}
