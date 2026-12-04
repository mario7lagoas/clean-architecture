package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.infrastructure.persistence.postgres.ConfigProperyEntityPostgres;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "postgres")
public class ConfigPropertyPostgresRepositoryImpl implements ConfigPropertyRepository {

    private final ConfigPropertyPostgresSpringData repositoryPostgres;

    public ConfigPropertyPostgresRepositoryImpl(ConfigPropertyPostgresSpringData repositoryPostgres) {
        this.repositoryPostgres = repositoryPostgres;
    }

    @Override
    public String findValueByKey(String key) {
        ConfigProperyEntityPostgres configProperty = repositoryPostgres.findByNameKey(key);
        return configProperty != null ? configProperty.getValueKey() : null;
    }
}
