package com.cleanarch.wishlist.interfaces.api.dto;

public class ErroResponseDTO {

    private final String message;

    public ErroResponseDTO(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
