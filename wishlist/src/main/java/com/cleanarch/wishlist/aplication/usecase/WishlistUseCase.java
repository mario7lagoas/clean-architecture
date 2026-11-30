package com.cleanarch.wishlist.aplication.usecase;

import com.cleanarch.wishlist.aplication.dto.ProductIdsResponse;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.expection.BusinessException;
import com.cleanarch.wishlist.domain.expection.NotFoundException;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.interfaces.config.WishlistPropertiesProvider;
import org.springframework.data.crossstore.ChangeSetPersister;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class WishlistUseCase {

    private final WishlistRepository wishlistRepository;
    private final WishlistPropertiesProvider wishlistPropertiesProvider;

    public WishlistUseCase(WishlistRepository wishlistRepository, WishlistPropertiesProvider wishlistPropertiesProvider) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistPropertiesProvider = wishlistPropertiesProvider;
    }

    public void addProduct(String customerId, String productId) {
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseGet(()-> new Wishlist(null, customerId, new HashSet<>()));

        if(wishlist.getProductIds().size() >= wishlistPropertiesProvider.getMaxProducts()){
            throw new BusinessException("Wishlist limit reached.");
        }

        if (wishlist.getProductIds().contains(new ProductId(productId))) {
            throw new BusinessException("Product already in wishlist");
        }

        wishlist.getProductIds().add(new ProductId(productId));
        wishlistRepository.save(wishlist);
    }

    public void removeProduct(String customerId, String productId) {
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        if (!wishlist.getProductIds().contains(new ProductId(productId))) {
            throw new NotFoundException("Product not found in wishlist");
        }

        wishlist.getProductIds().remove(new ProductId(productId));
        wishlistRepository.save(wishlist);
    }

    public void removeCustomerWishlist(String customerId) {
        Wishlist wishlist = wishlistRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));

        wishlistRepository.deleteByCustomerId(wishlist.getCustomerId());
    }

    public ProductIdsResponse getAllProducts(String customerId) {
        Optional<Wishlist> allProductsByCustomerId = wishlistRepository.findByCustomerId(customerId);
        Set<ProductId> productIds = allProductsByCustomerId
                .map(Wishlist::getProductIds)
                .orElse(Collections.emptySet());

         Set<String> ids = productIds.stream()
                .map(ProductId::toString)
                .collect(Collectors.toSet());

        return new ProductIdsResponse(ids);
    }
}
