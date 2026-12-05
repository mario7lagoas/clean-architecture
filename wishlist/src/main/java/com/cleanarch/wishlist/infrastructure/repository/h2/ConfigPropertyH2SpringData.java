package com.cleanarch.wishlist.infrastructure.repository.h2;

import com.cleanarch.wishlist.infrastructure.persistence.h2.ConfigPropertyEntityH2;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfigPropertyH2SpringData extends JpaRepository<ConfigPropertyEntityH2, String> {

    ConfigPropertyEntityH2 findByNameKey(String nameKey);
}
