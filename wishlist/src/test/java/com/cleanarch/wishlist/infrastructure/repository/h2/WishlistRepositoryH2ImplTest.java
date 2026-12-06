package com.cleanarch.wishlist.infrastructure.repository.h2;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import com.cleanarch.wishlist.infrastructure.persistence.h2.WishlistEntityH2;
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
class WishlistRepositoryH2ImplTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private WishlistPropertyH2SpringData h2Repository;

    @Mock
    private WishlistMapper wishlistMapper;

    private WishlistRepositoryH2Impl repository;

    @BeforeEach
    void setUp() {
        repository = new WishlistRepositoryH2Impl(h2Repository, wishlistMapper);
    }

    @Test
    void shouldFindWishlistAndMapItToDomain() {
        WishlistEntityH2 entity = entity();
        Wishlist domain = wishlist();
        when(h2Repository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(entity));
        when(wishlistMapper.toDomain(entity)).thenReturn(domain);

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isPresent());
        assertEquals(domain, result.orElseThrow());
        verify(h2Repository).findByCustomerId(CUSTOMER_ID);
        verify(wishlistMapper).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenWishlistEntityIsMissing() {
        when(h2Repository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isEmpty());
        verify(h2Repository).findByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldSaveMappedWishlistEntity() {
        Wishlist domain = wishlist();
        WishlistEntityH2 entity = entity();
        when(wishlistMapper.toH2Entity(domain)).thenReturn(entity);

        repository.save(domain);

        verify(wishlistMapper).toH2Entity(domain);
        verify(h2Repository).save(entity);
    }

    @Test
    void shouldDeleteWishlistByCustomerId() {
        repository.deleteByCustomerId(CUSTOMER_ID);

        verify(h2Repository).deleteByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldPropagateFindFailureWithoutMapping() {
        when(h2Repository.findByCustomerId(CUSTOMER_ID))
                .thenThrow(new IllegalStateException("H2 unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.findByCustomerId(CUSTOMER_ID)
        );

        assertEquals("H2 unavailable", exception.getMessage());
        verify(wishlistMapper, never()).toDomain(any(WishlistEntityH2.class));
    }

    private WishlistEntityH2 entity() {
        WishlistEntityH2 entity = new WishlistEntityH2();
        entity.setId(1L);
        entity.setCustomerId(CUSTOMER_ID);
        entity.setProductIds(Set.of("product-1"));
        return entity;
    }

    private Wishlist wishlist() {
        return new Wishlist("1", CUSTOMER_ID, Set.of());
    }
}
