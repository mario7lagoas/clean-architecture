package com.cleanarch.wishlist.application.usecase;

import com.cleanarch.wishlist.application.dto.ProductIdsResponse;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.expection.BusinessException;
import com.cleanarch.wishlist.domain.expection.NotFoundException;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistUseCaseImplTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final String PRODUCT_ID = "product-1";

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private WishlistPropertiesProvider wishlistPropertiesProvider;

    private WishlistUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new WishlistUseCaseImpl(wishlistRepository, wishlistPropertiesProvider);
    }

    @Test
    void shouldCreateAndSaveWishlistWhenAddingFirstProduct() {
        givenWishlistDoesNotExist();
        givenMaxProducts(5);

        useCase.addProduct(CUSTOMER_ID, PRODUCT_ID);

        ArgumentCaptor<Wishlist> captor = ArgumentCaptor.forClass(Wishlist.class);
        verify(wishlistRepository).save(captor.capture());

        Wishlist savedWishlist = captor.getValue();
        assertAll(
                () -> assertEquals(CUSTOMER_ID, savedWishlist.getCustomerId()),
                () -> assertEquals(Set.of(new ProductId(PRODUCT_ID)), savedWishlist.getProductIds())
        );
    }

    @Test
    void shouldAddProductToExistingWishlist() {
        Wishlist wishlist = wishlist();
        givenWishlist(wishlist);
        givenMaxProducts(5);

        useCase.addProduct(CUSTOMER_ID, PRODUCT_ID);

        assertTrue(wishlist.containsProduct(new ProductId(PRODUCT_ID)));
        verify(wishlistRepository).save(wishlist);
    }

    @Test
    void shouldRejectProductWhenWishlistLimitIsReached() {
        Wishlist wishlist = new Wishlist(
                "wishlist-1",
                CUSTOMER_ID,
                products("product-1", "product-2")
        );
        givenWishlist(wishlist);
        givenMaxProducts(2);

        assertException(
                BusinessException.class,
                "Wishlist limit reached.",
                () -> useCase.addProduct(CUSTOMER_ID, "product-3")
        );
        verify(wishlistRepository, never()).save(wishlist);
    }

    @Test
    void shouldRejectDuplicateProduct() {
        Wishlist wishlist = new Wishlist(
                "wishlist-1",
                CUSTOMER_ID,
                products(PRODUCT_ID)
        );
        givenWishlist(wishlist);
        givenMaxProducts(5);

        assertException(
                BusinessException.class,
                "Product already in wishlist",
                () -> useCase.addProduct(CUSTOMER_ID, PRODUCT_ID)
        );
        verify(wishlistRepository, never()).save(wishlist);
    }

    @Test
    void shouldRemoveProductFromExistingWishlist() {
        Wishlist wishlist = new Wishlist(
                "wishlist-1",
                CUSTOMER_ID,
                products(PRODUCT_ID)
        );
        givenWishlist(wishlist);

        useCase.removeProduct(CUSTOMER_ID, PRODUCT_ID);

        assertTrue(wishlist.getProductIds().isEmpty());
        verify(wishlistRepository).save(wishlist);
    }

    @Test
    void shouldThrowWhenRemovingProductFromMissingWishlist() {
        givenWishlistDoesNotExist();

        assertException(
                NotFoundException.class,
                "Wishlist not found",
                () -> useCase.removeProduct(CUSTOMER_ID, PRODUCT_ID)
        );
        verify(wishlistRepository, never()).save(any(Wishlist.class));
    }

    @Test
    void shouldThrowWhenProductIsNotInWishlist() {
        Wishlist wishlist = wishlist();
        givenWishlist(wishlist);

        assertException(
                NotFoundException.class,
                "Product not found in wishlist",
                () -> useCase.removeProduct(CUSTOMER_ID, PRODUCT_ID)
        );
        verify(wishlistRepository, never()).save(wishlist);
    }

    @Test
    void shouldDeleteCustomerWishlist() {
        Wishlist wishlist = wishlist();
        givenWishlist(wishlist);

        useCase.removeCustomerWishlist(CUSTOMER_ID);

        verify(wishlistRepository).deleteByCustomerId(CUSTOMER_ID);
    }

    @Test
    void shouldThrowWhenDeletingMissingCustomerWishlist() {
        givenWishlistDoesNotExist();

        assertException(
                NotFoundException.class,
                "Wishlist not found",
                () -> useCase.removeCustomerWishlist(CUSTOMER_ID)
        );
        verify(wishlistRepository, never()).deleteByCustomerId(anyString());
    }

    @Test
    void shouldReturnAllProductsForCustomer() {
        Wishlist wishlist = new Wishlist(
                "wishlist-1",
                CUSTOMER_ID,
                products("product-1", "product-2")
        );
        givenWishlist(wishlist);

        ProductIdsResponse response = useCase.getAllProducts(CUSTOMER_ID);

        assertEquals(Set.of("product-1", "product-2"), response.getProductIds());
    }

    @Test
    void shouldReturnEmptySetWhenCustomerHasNoWishlist() {
        givenWishlistDoesNotExist();

        ProductIdsResponse response = useCase.getAllProducts(CUSTOMER_ID);

        assertTrue(response.getProductIds().isEmpty());
    }

    @Test
    void shouldRejectBlankCustomerIdForAllCustomerOperations() {
        assertAll(
                () -> assertInvalidCustomerId(() -> useCase.addProduct(" ", PRODUCT_ID)),
                () -> assertInvalidCustomerId(() -> useCase.removeProduct("", PRODUCT_ID)),
                () -> assertInvalidCustomerId(() -> useCase.removeCustomerWishlist(null)),
                () -> assertInvalidCustomerId(() -> useCase.getAllProducts(" "))
        );

        verifyNoInteractions(wishlistRepository, wishlistPropertiesProvider);
    }

    @Test
    void shouldRejectBlankProductIdWhenAddingOrRemovingProduct() {
        assertAll(
                () -> assertInvalidProductId(() -> useCase.addProduct(CUSTOMER_ID, " ")),
                () -> assertInvalidProductId(() -> useCase.removeProduct(CUSTOMER_ID, null))
        );

        verifyNoInteractions(wishlistRepository, wishlistPropertiesProvider);
    }

    private void givenWishlist(Wishlist wishlist) {
        when(wishlistRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(wishlist));
    }

    private void givenWishlistDoesNotExist() {
        when(wishlistRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());
    }

    private void givenMaxProducts(int maxProducts) {
        when(wishlistPropertiesProvider.getMaxProducts()).thenReturn(maxProducts);
    }

    private Wishlist wishlist() {
        return new Wishlist("wishlist-1", CUSTOMER_ID, new HashSet<>());
    }

    private Set<ProductId> products(String... productIds) {
        Set<ProductId> result = new HashSet<>();
        for (String productId : productIds) {
            result.add(new ProductId(productId));
        }
        return result;
    }

    private void assertInvalidCustomerId(org.junit.jupiter.api.function.Executable executable) {
        assertException(
                IllegalArgumentException.class,
                "Customer ID cannot be null or blank",
                executable
        );
    }

    private void assertInvalidProductId(org.junit.jupiter.api.function.Executable executable) {
        assertException(
                IllegalArgumentException.class,
                "Product ID cannot be null or blank",
                executable
        );
    }

    private <T extends Throwable> void assertException(
            Class<T> exceptionType,
            String expectedMessage,
            org.junit.jupiter.api.function.Executable executable
    ) {
        T exception = assertThrows(exceptionType, executable);
        assertEquals(expectedMessage, exception.getMessage());
    }
}
