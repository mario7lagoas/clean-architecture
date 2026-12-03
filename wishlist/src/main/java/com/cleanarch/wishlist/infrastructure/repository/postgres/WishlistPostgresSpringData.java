package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.infrastructure.persistence.postgres.WishlistEntityPostgres;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WishlistPostgresSpringData extends JpaRepository<WishlistEntityPostgres, Long> {

    Optional<WishlistEntityPostgres> findByCustomerId(String customerId);
    void deleteByCustomerId(String customerId);
}
