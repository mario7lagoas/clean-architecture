package com.cleanarch.wishlist.infrastructure.web.handler;

import com.cleanarch.wishlist.domain.expection.BusinessException;
import com.cleanarch.wishlist.domain.expection.NotFoundException;
import com.cleanarch.wishlist.interfaces.api.dto.ErroResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.NoHandlerFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertAll;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleBusinessExceptionAsBadRequest() {
        ResponseEntity<ErroResponseDTO> response = handler.handleBusinessException(
                new BusinessException("Wishlist limit reached.")
        );

        assertErrorResponse(response, HttpStatus.BAD_REQUEST, "Wishlist limit reached.");
    }

    @Test
    void shouldHandleNotFoundExceptionAsNotFound() {
        ResponseEntity<ErroResponseDTO> response = handler.handleNotFoundException(
                new NotFoundException("Wishlist not found")
        );

        assertErrorResponse(response, HttpStatus.NOT_FOUND, "Wishlist not found");
    }

    @Test
    void shouldHandleIllegalArgumentExceptionAsBadRequest() {
        ResponseEntity<ErroResponseDTO> response = handler.handleIllegalArgumentException(
                new IllegalArgumentException("Customer ID cannot be null or blank")
        );

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "Invalid argument: Customer ID cannot be null or blank"
        );
    }

    @Test
    void shouldHandleNoHandlerFoundExceptionAsBadRequest() {
        NoHandlerFoundException exception = new NoHandlerFoundException(
                "GET",
                "/api/wishlists",
                null
        );

        ResponseEntity<ErroResponseDTO> response = handler.handleNoHandlerFoundException(exception);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "The required parameter is not in the path."
        );
    }

    private void assertErrorResponse(
            ResponseEntity<ErroResponseDTO> response,
            HttpStatus expectedStatus,
            String expectedMessage
    ) {
        assertAll(
                () -> assertEquals(expectedStatus, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertEquals(expectedMessage, response.getBody().getMessage())
        );
    }
}
