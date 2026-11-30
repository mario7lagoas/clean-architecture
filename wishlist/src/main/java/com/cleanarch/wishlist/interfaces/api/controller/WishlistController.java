package com.cleanarch.wishlist.interfaces.api.controller;

import com.cleanarch.wishlist.aplication.usecase.WishlistUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlists")
public class WishlistController {

    private final WishlistUseCase wishlistUseCase;

    public WishlistController(WishlistUseCase wishlistUseCase) {
        this.wishlistUseCase = wishlistUseCase;
    }

    @PostMapping("/{customerId}/products/{productId}")
    public ResponseEntity<Void> addProductToWishlist(@PathVariable String customerId, @PathVariable String productId) {
        wishlistUseCase.addProduct(customerId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{customerId}/products/{productId}")
    public ResponseEntity<Void> removeProduct(@PathVariable String customerId, @PathVariable String productId) {
        wishlistUseCase.removeProduct(customerId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> removeCustomerWishlist(@PathVariable String customerId) {
        wishlistUseCase.removeCustomerWishlist(customerId);
        return ResponseEntity.noContent().build();
    }
}
