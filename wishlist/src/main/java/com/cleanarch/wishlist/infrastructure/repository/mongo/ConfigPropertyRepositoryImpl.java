package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.infrastructure.persistence.ConfigPropertyDocument;
import com.cleanarch.wishlist.infrastructure.repository.ConfigPropertyMongoSpringData;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "mongo")
public class ConfigPropertyRepositoryImpl implements ConfigPropertyRepository {
    private final ConfigPropertyMongoSpringData configPropertyMongoSpringData;

    public ConfigPropertyRepositoryImpl(ConfigPropertyMongoSpringData configPropertyMongoSpringData) {
        this.configPropertyMongoSpringData = configPropertyMongoSpringData;
    }

    @Override
    public String findValueByKey(String key) {
        ConfigPropertyDocument doc = configPropertyMongoSpringData.findByKey(key);
        return doc != null ? doc.getValue() : null;
    }
}
