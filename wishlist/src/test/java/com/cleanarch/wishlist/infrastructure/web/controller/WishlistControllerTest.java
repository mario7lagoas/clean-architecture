package com.cleanarch.wishlist.infrastructure.web.controller;

import com.cleanarch.wishlist.application.dto.ProductsResponse;
import com.cleanarch.wishlist.application.usecase.WishlistUseCase;
import com.cleanarch.wishlist.interfaces.api.dto.ProductsResponseDTO;
import com.cleanarch.wishlist.interfaces.api.dto.ResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistControllerTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final String PRODUCT_ID = "product-1";

    @Mock
    private WishlistUseCase wishlistUseCase;

    private WishlistController controller;

    @BeforeEach
    void setUp() {
        controller = new WishlistController(wishlistUseCase);
    }

    @Test
    void shouldAddProductAndReturnCreated() {
        ResponseEntity<Void> response = controller.addProductToWishlist(CUSTOMER_ID, PRODUCT_ID);

        verify(wishlistUseCase).addProduct(CUSTOMER_ID, PRODUCT_ID);
        assertAll(
                () -> assertEquals(HttpStatus.CREATED, response.getStatusCode()),
                () -> assertNull(response.getBody())
        );
    }

    @Test
    void shouldRemoveProductAndReturnNoContent() {
        ResponseEntity<Void> response = controller.removeProduct(CUSTOMER_ID, PRODUCT_ID);

        verify(wishlistUseCase).removeProduct(CUSTOMER_ID, PRODUCT_ID);
        assertAll(
                () -> assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode()),
                () -> assertNull(response.getBody())
        );
    }

    @Test
    void shouldRemoveCustomerWishlistAndReturnNoContent() {
        ResponseEntity<Void> response = controller.removeCustomerWishlist(CUSTOMER_ID);

        verify(wishlistUseCase).removeCustomerWishlist(CUSTOMER_ID);
        assertAll(
                () -> assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode()),
                () -> assertNull(response.getBody())
        );
    }

    @Test
    void shouldGetAllProductsAndReturnSuccessResponse() {
        ProductsResponse useCaseResponse = new ProductsResponse(
                Set.of("product-1", "product-2"),
                Map.of("product-1", "Buy it")
        );
        when(wishlistUseCase.getAllProducts(CUSTOMER_ID)).thenReturn(useCaseResponse);

        ResponseEntity<ResponseDTO<ProductsResponseDTO>> response =
                controller.getAllProducts(CUSTOMER_ID);

        verify(wishlistUseCase).getAllProducts(CUSTOMER_ID);
        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals("Success", response.getBody().getMessage()),
                () -> assertEquals(HttpStatus.OK.value(), response.getBody().getStatus()),
                () -> assertEquals(Set.of("product-1", "product-2"),
                        response.getBody().getData().getProductIds()),
                () -> assertEquals(Map.of("product-1", "Buy it"),
                        response.getBody().getData().getProductNotes())
        );
    }

    @Test
    void shouldReturnEmptyProductSet() {
        when(wishlistUseCase.getAllProducts(CUSTOMER_ID))
                .thenReturn(new ProductsResponse(Set.of(), Map.of()));

        ResponseEntity<ResponseDTO<ProductsResponseDTO>> response =
                controller.getAllProducts(CUSTOMER_ID);

        assertEquals(Set.of(), response.getBody().getData().getProductIds());
    }

    @Test
    void shouldPropagateUseCaseExceptionFromAddProduct() {
        doThrow(new IllegalArgumentException("Invalid product"))
                .when(wishlistUseCase)
                .addProduct(CUSTOMER_ID, PRODUCT_ID);

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.addProductToWishlist(CUSTOMER_ID, PRODUCT_ID)
        );
    }

    @Test
    void shouldCallUseCaseAndReturnOk(){

        String note = "note1";

        ResponseEntity<Void> response = controller.addNote(CUSTOMER_ID, PRODUCT_ID, note);

        verify(wishlistUseCase).addNoteToProduct(CUSTOMER_ID, PRODUCT_ID, note);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldCallUseCaseAndReturnNote(){

        String note = "note1";

        when(wishlistUseCase.getNoteForProduct(CUSTOMER_ID, PRODUCT_ID)).thenReturn(note);

        ResponseEntity<String> response = controller.getNote(CUSTOMER_ID, PRODUCT_ID);

        verify(wishlistUseCase).getNoteForProduct(CUSTOMER_ID, PRODUCT_ID);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(note, response.getBody());
    }
}
