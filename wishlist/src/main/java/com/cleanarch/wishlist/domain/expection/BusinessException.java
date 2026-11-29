package com.cleanarch.wishlist.domain.expection;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
