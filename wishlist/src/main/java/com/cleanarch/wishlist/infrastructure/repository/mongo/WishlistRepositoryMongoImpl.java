package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.persistence.mongo.WishlistDocumentMongo;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "mongo")
public class WishlistRepositoryMongoImpl implements WishlistRepository {
    private final WishlistMongoSpringData repositoryMongo;
    private final WishlistMapper wishlistMapper;

    public WishlistRepositoryMongoImpl(WishlistMongoSpringData repositoryMongo, WishlistMapper wishlistMapper) {
        this.repositoryMongo = repositoryMongo;
        this.wishlistMapper = wishlistMapper;
    }

    @Override
    public Optional<Wishlist> findByCustomerId(String customerId) {
        return repositoryMongo.findByCustomerId(customerId)
                .map(wishlistMapper::toDomain);
    }

    @Override
    public void save(Wishlist wishlist) {
        WishlistDocumentMongo doc = wishlistMapper.toDocument(wishlist);
        repositoryMongo.save(doc);
    }

    @Override
    public void deleteByCustomerId(String customerId) {
        repositoryMongo.deleteByCustomerId(customerId);
    }
}
