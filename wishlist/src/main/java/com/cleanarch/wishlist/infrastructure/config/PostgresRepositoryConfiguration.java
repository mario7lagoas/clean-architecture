package com.cleanarch.wishlist.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "postgres")
@EnableJpaRepositories(basePackages = "com.cleanarch.wishlist.infrastructure.repository.postgres")
public class PostgresRepositoryConfiguration {
}
