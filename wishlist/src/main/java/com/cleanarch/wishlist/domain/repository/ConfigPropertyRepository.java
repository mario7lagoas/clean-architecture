package com.cleanarch.wishlist.domain.repository;

public interface ConfigPropertyRepository {
    String findValueByKey(String key);
}
