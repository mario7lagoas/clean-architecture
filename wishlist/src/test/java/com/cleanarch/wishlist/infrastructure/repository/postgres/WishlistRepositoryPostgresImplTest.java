package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import com.cleanarch.wishlist.infrastructure.persistence.postgres.WishlistEntityPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistRepositoryPostgresImplTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private WishlistPostgresSpringData postgresRepository;

    @Mock
    private WishlistMapper wishlistMapper;

    private WishlistRepositoryPostgresImpl repository;

    @BeforeEach
    void setUp() {
        repository = new WishlistRepositoryPostgresImpl(postgresRepository, wishlistMapper);
    }

    @Test
    void shouldFindWishlistAndMapItToDomain() {
        WishlistEntityPostgres entity = entity();
        Wishlist domain = wishlist();
        when(postgresRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(entity));
        when(wishlistMapper.toDomain(entity)).thenReturn(domain);

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isPresent());
        assertEquals(domain, result.orElseThrow());
        verify(postgresRepository).findByCustomerId(CUSTOMER_ID);
        verify(wishlistMapper).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenWishlistEntityIsMissing() {
        when(postgresRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isEmpty());
        verify(postgresRepository).findByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldSaveMappedWishlistEntity() {
        Wishlist domain = wishlist();
        WishlistEntityPostgres entity = entity();
        when(wishlistMapper.toPostgresEntity(domain)).thenReturn(entity);

        repository.save(domain);

        verify(wishlistMapper).toPostgresEntity(domain);
        verify(postgresRepository).save(entity);
    }

    @Test
    void shouldDeleteWishlistByCustomerId() {
        repository.deleteByCustomerId(CUSTOMER_ID);

        verify(postgresRepository).deleteByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldNotMapWhenPostgresFindThrows() {
        when(postgresRepository.findByCustomerId(CUSTOMER_ID))
                .thenThrow(new IllegalStateException("PostgreSQL unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.findByCustomerId(CUSTOMER_ID)
        );

        assertEquals("PostgreSQL unavailable", exception.getMessage());
        verify(wishlistMapper, never()).toDomain(any(WishlistEntityPostgres.class));
    }

    private WishlistEntityPostgres entity() {
        WishlistEntityPostgres entity = new WishlistEntityPostgres();
        entity.setId(1L);
        entity.setCustomerId(CUSTOMER_ID);
        entity.setProductIds(Set.of("product-1"));
        return entity;
    }

    private Wishlist wishlist() {
        return new Wishlist("1", CUSTOMER_ID, Set.of());
    }
}
