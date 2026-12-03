package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import com.cleanarch.wishlist.infrastructure.persistence.postgres.WishlistEntityPostgres;
import jakarta.transaction.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "POSTGRES")
public class WishlistRepositoryPostgresImpl implements WishlistRepository {
    private final WishlistPostgresSpringData repositoryPostgres;
    private final WishlistMapper wishlistMapper;

    public WishlistRepositoryPostgresImpl(WishlistPostgresSpringData repositoryPostgres, WishlistMapper wishlistMapper) {
        this.repositoryPostgres = repositoryPostgres;
        this.wishlistMapper = wishlistMapper;
    }

    @Override
    public Optional<Wishlist> findByCustomerId(String customerId) {
        return repositoryPostgres.findByCustomerId(customerId)
                .map(wishlistMapper::toDomain);
    }

    @Override
    public void save(Wishlist wishlist) {
        WishlistEntityPostgres entity = wishlistMapper.toPostgresEntity(wishlist);
        repositoryPostgres.save(entity);
    }

    @Override
    @Transactional
    public void deleteByCustomerId(String customerId) {
        repositoryPostgres.deleteByCustomerId(customerId);
    }
}
