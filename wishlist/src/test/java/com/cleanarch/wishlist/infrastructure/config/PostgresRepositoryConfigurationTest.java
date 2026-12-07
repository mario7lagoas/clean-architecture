package com.cleanarch.wishlist.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PostgresRepositoryConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PostgresRepositoryConfiguration.class);

    @Test
    void shouldNotLoadConfigurationWhenRepositoryTypeIsMongo() {
        contextRunner
                .withPropertyValues("wishlist.repository.type=mongo")
                .run(context -> assertFalse(context.containsBean("postgresRepositoryConfiguration")));
    }

    @Test
    void shouldNotLoadConfigurationWhenRepositoryTypeIsMissing() {
        contextRunner.run(context ->
                assertFalse(context.containsBean("postgresRepositoryConfiguration"))
        );
    }

    @Test
    void shouldEnableConfigurationOnlyWhenPostgresRepositoryTypeIsSelected() {
        ConditionalOnProperty condition = PostgresRepositoryConfiguration.class
                .getAnnotation(ConditionalOnProperty.class);

        assertNotNull(condition);
        assertEquals("wishlist.repository.type", condition.name()[0]);
        assertEquals("postgres", condition.havingValue());
        assertFalse(condition.matchIfMissing());
    }

    @Test
    void shouldScanPostgresRepositoryPackage() {
        EnableJpaRepositories repositories = PostgresRepositoryConfiguration.class
                .getAnnotation(EnableJpaRepositories.class);

        assertNotNull(repositories);
        assertEquals(
                "com.cleanarch.wishlist.infrastructure.repository.postgres",
                repositories.basePackages()[0]
        );
    }
}
