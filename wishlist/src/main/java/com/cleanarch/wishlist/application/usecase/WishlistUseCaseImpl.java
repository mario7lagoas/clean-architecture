package com.cleanarch.wishlist.application.usecase;

import com.cleanarch.wishlist.application.dto.ProductsResponse;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.expection.BusinessException;
import com.cleanarch.wishlist.domain.expection.NotFoundException;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;

import java.util.*;
import java.util.stream.Collectors;

public class WishlistUseCaseImpl implements WishlistUseCase {

    private final WishlistRepository wishlistRepository;
    private final WishlistPropertiesProvider wishlistPropertiesProvider;

    public WishlistUseCaseImpl(WishlistRepository wishlistRepository, WishlistPropertiesProvider wishlistPropertiesProvider) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistPropertiesProvider = wishlistPropertiesProvider;
    }

    private void validateCustomerId(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be null or blank");
        }
    }

    private void validateProductId(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be null or blank");
        }
    }

    @Override
    public void addProduct(String customerId, String productId) {
        validateCustomerId(customerId);
        validateProductId(productId);
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseGet(()-> new Wishlist(null, customerId, new HashSet<>()));

        if(!wishlist.canAddProduct(wishlistPropertiesProvider.getMaxProducts())){
            throw new BusinessException("Wishlist limit reached.");
        }

        if (wishlist.containsProduct(new ProductId(productId))) {
            throw new BusinessException("Product already in wishlist");
        }

        wishlist.getProductIds().add(new ProductId(productId));
        wishlistRepository.save(wishlist);
    }

    @Override
    public void removeProduct(String customerId, String productId) {
        validateCustomerId(customerId);
        validateProductId(productId);
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        if (!wishlist.getProductIds().contains(new ProductId(productId))) {
            throw new NotFoundException("Product not found in wishlist");
        }

        wishlist.getProductIds().remove(new ProductId(productId));
        wishlistRepository.save(wishlist);
    }

    @Override
    public void removeCustomerWishlist(String customerId) {
        validateCustomerId(customerId);
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        wishlistRepository.deleteByCustomerId(wishlist.getCustomerId());
    }

    @Override
    public ProductsResponse getAllProducts(String customerId) {
        validateCustomerId(customerId);
        Optional<Wishlist> allProductsByCustomerId = wishlistRepository.findByCustomerId(customerId);
        Set<ProductId> productIds = allProductsByCustomerId
                .map(Wishlist::getProductIds)
                .orElse(Collections.emptySet());

         Set<String> ids = productIds.stream()
                .map(ProductId::toString)
                .collect(Collectors.toSet());

         Map<String, String> productNotes = allProductsByCustomerId
                .map(w -> w.getProductNotes().entrySet().stream()
                        .collect(Collectors
                                .toMap(e -> e.getKey().toString(), Map.Entry::getValue)
                        )
                ).orElse(Collections.emptyMap());

        return new ProductsResponse(ids, productNotes);
    }

    @Override
    public void addNoteToProduct(String customerId, String productId, String note) {
        validateCustomerId(customerId);
        validateProductId(productId);

        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        if (!wishlist.containsProduct(new ProductId(productId))) {
            throw new NotFoundException("Product not found in wishlist");
        }

        wishlist.addNoteToProduct(new ProductId(productId), note);
        wishlistRepository.save(wishlist);
    }

    @Override
    public String getNoteForProduct(String customerId, String productId) {
        validateCustomerId(customerId);
        validateProductId(productId);

        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        if (!wishlist.containsProduct(new ProductId(productId))) {
            throw new NotFoundException("Product not found in wishlist");
        }

        return wishlist.getNote(new ProductId(productId));
    }
}
