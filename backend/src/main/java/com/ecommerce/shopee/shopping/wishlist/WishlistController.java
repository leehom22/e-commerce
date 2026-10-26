package com.ecommerce.shopee.shopping.wishlist;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.shopping.wishlist.dto.CreateWishlistRequest;
import com.ecommerce.shopee.shopping.wishlist.dto.WishlistResponse;
import com.ecommerce.shopee.shopping.wishlist.service.WishlistService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/wishlists")
@Tag(
    name = "Wishlist",
    description = "Wishlist management APIs"
)
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping
    @Operation(
        summary = "Add variant to wishlist",
        description = "Adds a product variant to a user's wishlist"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Added to wishlist successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Product variant not found"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Variant already exists in wishlist"
        )
    })
    public ResponseEntity<WishlistResponse> addToWishlist(
            @Valid @RequestBody CreateWishlistRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {

        if (request.getUserId() == null) {
            request.setUserId(currentUser.getId());
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(wishlistService.addToWishlist(request));
    }

    @GetMapping("/me")
    @Operation(
        summary = "Get current user's wishlist",
        description = "Retrieves all wishlist items for the authenticated user"
    )
    public ResponseEntity<List<WishlistResponse>> getMyWishlist(
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.ok(
                wishlistService.getWishlistByUserId(currentUser.getId())
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(
        summary = "Get user's wishlist",
        description = "Retrieves all wishlist items belonging to a user"
    )
    public ResponseEntity<List<WishlistResponse>> getWishlistByUserId(
            @Parameter(
                description = "User ID",
                example = "1"
            )
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                wishlistService.getWishlistByUserId(userId)
        );
    }

    @DeleteMapping("/{wishlistId}")
    @Operation(
        summary = "Remove wishlist item",
        description = "Removes an item from a user's wishlist"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Wishlist item removed successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Wishlist item not found"
        )
    })
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long wishlistId,
            @AuthenticationPrincipal UserAccount currentUser) {

        wishlistService.removeFromWishlist(wishlistId);

        return ResponseEntity.noContent().build();
    }
}