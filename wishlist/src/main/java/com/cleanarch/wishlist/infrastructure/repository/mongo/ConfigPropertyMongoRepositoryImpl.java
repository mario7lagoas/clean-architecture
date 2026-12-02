package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.infrastructure.persistence.mongo.ConfigPropertyDocumentMongo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "wishlist.repository.type", havingValue = "mongo")
public class ConfigPropertyMongoRepositoryImpl implements ConfigPropertyRepository {
    private final ConfigPropertyMongoSpringData configPropertyMongoSpringData;

    public ConfigPropertyMongoRepositoryImpl(ConfigPropertyMongoSpringData configPropertyMongoSpringData) {
        this.configPropertyMongoSpringData = configPropertyMongoSpringData;
    }

    @Override
    public String findValueByKey(String key) {
        ConfigPropertyDocumentMongo doc = configPropertyMongoSpringData.findByNameKey(key);
        return doc != null ? doc.getValueKey() : null;
    }
}
