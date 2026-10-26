package com.ecommerce.shopee.shopping.cartItem;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.shopping.cartItem.dto.CartItemResponse;
import com.ecommerce.shopee.shopping.cartItem.dto.CreateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.dto.UpdateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.service.CartItemService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/cart-items")
@Tag(
    name = "Cart Items",
    description = "Shopping cart item management APIs"
)
public class CartItemController {
    
    private final CartItemService cartItemService;

    public CartItemController(CartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping("/cart/{cartId}")
    @Operation(
        summary = "Add item to cart",
        description = "Adds a product variant to a shopping cart"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Item added successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Cart or product variant not found"
        )
    })
    public ResponseEntity<CartItemResponse> addItem(
            @Parameter (
                description = "Cart ID",
                example = "1"
            )
            @PathVariable Long cartId,

            @Valid @RequestBody CreateCartItemRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {

        return ResponseEntity.ok(
                cartItemService.addItem(cartId, request)
        );
    }

    @GetMapping("/cart/{cartId}")
    @Operation(
        summary = "Get cart items",
        description = "Retrieves all items belonging to a cart"
    )
    public ResponseEntity<List<CartItemResponse>> getCartItems(
            @PathVariable Long cartId) {

        return ResponseEntity.ok(
                cartItemService.getCartItems(cartId)
        );
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get cart item",
        description = "Retrieves a cart item by ID"
    )
    public ResponseEntity<CartItemResponse> getCartItemById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                cartItemService.getCartItemById(id)
        );
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update cart item",
        description = "Updates the quantity of a cart item"
    )
    public ResponseEntity<CartItemResponse> updateCartItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCartItemRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {

        return ResponseEntity.ok(
                cartItemService.updateCartItem(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remove cart item",
        description = "Removes an item from the shopping cart"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Cart item removed successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Cart item not found"
        )
    })
    public ResponseEntity<Void> deleteCartItem(
            @PathVariable Long id,
            @AuthenticationPrincipal UserAccount currentUser) {

        cartItemService.deleteCartItem(id);

        return ResponseEntity.noContent().build();
    }
}
