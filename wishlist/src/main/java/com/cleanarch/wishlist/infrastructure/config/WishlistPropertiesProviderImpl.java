package com.cleanarch.wishlist.infrastructure.config;

import com.cleanarch.wishlist.infrastructure.persistence.ConfigPropertyDocument;
import com.cleanarch.wishlist.infrastructure.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class WishlistPropertiesProviderImpl implements WishlistPropertiesProvider {

    private static final Logger LOGGER = LogManager.getLogger(WishlistPropertiesProviderImpl.class);

    private final ConfigPropertyRepository configPropertyRepository;

    public WishlistPropertiesProviderImpl(ConfigPropertyRepository configPropertyRepository) {
        this.configPropertyRepository = configPropertyRepository;
    }

    @Override
    public int getMaxProducts() {
        LOGGER.info("finding value of maxProducts in config Repository.");
        ConfigPropertyDocument propertyDocument = configPropertyRepository.findByKey("wishlist.maxProducts");
        if (propertyDocument != null){
            try{
                return Integer.parseInt(propertyDocument.getValue());
            } catch (NumberFormatException e){
                LOGGER.warn("Value found for maxProducts {}", propertyDocument.getValue());
            }
        }
        return 6;
    }
}
