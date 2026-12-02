package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.infrastructure.persistence.mongo.WishlistDocumentMongo;
import com.cleanarch.wishlist.infrastructure.persistence.WishlistMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistRepositoryMongoImplTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private WishlistMongoSpringData mongoRepository;

    @Mock
    private WishlistMapper wishlistMapper;

    private WishlistRepositoryMongoImpl repository;

    @BeforeEach
    void setUp() {
        repository = new WishlistRepositoryMongoImpl(mongoRepository, wishlistMapper);
    }

    @Test
    void shouldFindWishlistAndMapItToDomain() {
        WishlistDocumentMongo document = document();
        Wishlist domain = wishlist();
        when(mongoRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(document));
        when(wishlistMapper.toDomain(document)).thenReturn(domain);

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isPresent());
        assertEquals(domain, result.orElseThrow());
        verify(mongoRepository).findByCustomerId(CUSTOMER_ID);
        verify(wishlistMapper).toDomain(document);
    }

    @Test
    void shouldReturnEmptyWhenWishlistDocumentIsMissing() {
        when(mongoRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        Optional<Wishlist> result = repository.findByCustomerId(CUSTOMER_ID);

        assertTrue(result.isEmpty());
        verify(mongoRepository).findByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldSaveMappedWishlistDocument() {
        Wishlist domain = wishlist();
        WishlistDocumentMongo document = document();
        when(wishlistMapper.toDocument(domain)).thenReturn(document);

        repository.save(domain);

        verify(wishlistMapper).toDocument(domain);
        verify(mongoRepository).save(document);
    }

    @Test
    void shouldDeleteWishlistByCustomerId() {
        repository.deleteByCustomerId(CUSTOMER_ID);

        verify(mongoRepository).deleteByCustomerId(CUSTOMER_ID);
        verifyNoInteractions(wishlistMapper);
    }

    @Test
    void shouldNotMapWhenMongoFindThrows() {
        when(mongoRepository.findByCustomerId(CUSTOMER_ID))
                .thenThrow(new IllegalStateException("MongoDB unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.findByCustomerId(CUSTOMER_ID)
        );

        assertEquals("MongoDB unavailable", exception.getMessage());
        verify(wishlistMapper, never()).toDomain(org.mockito.ArgumentMatchers.any(WishlistDocumentMongo.class));
    }

    private WishlistDocumentMongo document() {
        return new WishlistDocumentMongo("wishlist-1", CUSTOMER_ID, Set.of("product-1"));
    }

    private Wishlist wishlist() {
        return new Wishlist("wishlist-1", CUSTOMER_ID, new HashSet<>());
    }
}
