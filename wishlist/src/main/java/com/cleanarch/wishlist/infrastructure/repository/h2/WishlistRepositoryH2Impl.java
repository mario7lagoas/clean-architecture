package com.cleanarch.wishlist.infrastructure.repository.h2;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import com.cleanarch.wishlist.infrastructure.persistence.h2.WishlistEntityH2;
import com.cleanarch.wishlist.infrastructure.persistence.postgres.WishlistEntityPostgres;
import jakarta.transaction.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "h2")
public class WishlistRepositoryH2Impl implements WishlistRepository {

    private final WishlistPropertyH2SpringData wishlistPropertyH2SpringData;
    private final WishlistMapper wishlistMapper;

    public WishlistRepositoryH2Impl(WishlistPropertyH2SpringData wishlistPropertyH2SpringData, WishlistMapper wishlistMapper) {
        this.wishlistPropertyH2SpringData = wishlistPropertyH2SpringData;
        this.wishlistMapper = wishlistMapper;
    }

    @Override
    public Optional<Wishlist> findByCustomerId(String customerId) {
        return wishlistPropertyH2SpringData.findByCustomerId(customerId)
                .map(wishlistMapper::toDomain);
    }

    @Override
    public void save(Wishlist wishlist) {

        WishlistEntityH2 entity = wishlistMapper.toH2Entity(wishlist);
        wishlistPropertyH2SpringData.save(entity);
    }

    @Override
    @Transactional
    public void deleteByCustomerId(String customerId) {
        wishlistPropertyH2SpringData.deleteByCustomerId(customerId);
    }
}
