package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.infrastructure.persistence.ConfigPropertyDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ConfigPropertyMongoSpringData extends MongoRepository<ConfigPropertyDocument, String> {

    ConfigPropertyDocument findByKey(String key);
}

