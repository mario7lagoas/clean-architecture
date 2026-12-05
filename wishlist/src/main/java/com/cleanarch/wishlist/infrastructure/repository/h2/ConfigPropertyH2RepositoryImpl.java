package com.cleanarch.wishlist.infrastructure.repository.h2;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.infrastructure.persistence.h2.ConfigPropertyEntityH2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "h2")
public class ConfigPropertyH2RepositoryImpl implements ConfigPropertyRepository {

    private final ConfigPropertyH2SpringData repositoryH2;

    public ConfigPropertyH2RepositoryImpl(ConfigPropertyH2SpringData repositoryH2) {
        this.repositoryH2 = repositoryH2;
    }

    @Override
    public String findValueByKey(String key) {
        ConfigPropertyEntityH2 configProperty = repositoryH2.findByNameKey(key);
        return configProperty != null ? configProperty.getValueKey() : null;
    }
}
