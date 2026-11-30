package com.cleanarch.wishlist.infrastructure.web.handler;

import com.cleanarch.wishlist.domain.expection.BusinessException;
import com.cleanarch.wishlist.domain.expection.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.NoHandlerFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleBusinessExceptionAsBadRequest() {
        ResponseEntity<String> response = handler.handleBusinessException(
                new BusinessException("Wishlist limit reached.")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Wishlist limit reached.", response.getBody());
    }

    @Test
    void shouldHandleNotFoundExceptionAsNotFound() {
        ResponseEntity<String> response = handler.handleNotFoundException(
                new NotFoundException("Wishlist not found")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Wishlist not found", response.getBody());
    }

    @Test
    void shouldHandleIllegalArgumentExceptionAsBadRequest() {
        ResponseEntity<String> response = handler.handleIllegalArgumentException(
                new IllegalArgumentException("Customer ID cannot be null or blank")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid argument: Customer ID cannot be null or blank",
                response.getBody()
        );
    }

    @Test
    void shouldHandleNoHandlerFoundExceptionAsBadRequest() {
        NoHandlerFoundException exception = new NoHandlerFoundException(
                "GET",
                "/api/wishlists",
                null
        );

        ResponseEntity<String> response = handler.handleNoHandlerFoundException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("The required parameter is not in the path.", response.getBody());
    }
}
