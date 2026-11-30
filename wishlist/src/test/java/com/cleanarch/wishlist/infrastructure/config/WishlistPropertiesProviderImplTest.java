package com.cleanarch.wishlist.infrastructure.config;

import com.cleanarch.wishlist.infrastructure.persistence.ConfigPropertyDocument;
import com.cleanarch.wishlist.infrastructure.repository.ConfigPropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistPropertiesProviderImplTest {

    private static final String MAX_PRODUCTS_KEY = "wishlist.maxProducts";
    private static final int DEFAULT_MAX_PRODUCTS = 6;

    @Mock
    private ConfigPropertyRepository configPropertyRepository;

    private WishlistPropertiesProviderImpl provider;

    @BeforeEach
    void setUp() {
        provider = new WishlistPropertiesProviderImpl(configPropertyRepository);
    }

    @Test
    void shouldReturnConfiguredMaxProducts() {
        ConfigPropertyDocument property = property("10");
        when(configPropertyRepository.findByKey(MAX_PRODUCTS_KEY)).thenReturn(property);

        int maxProducts = provider.getMaxProducts();

        assertEquals(10, maxProducts);
        verify(configPropertyRepository).findByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultWhenPropertyIsMissing() {
        when(configPropertyRepository.findByKey(MAX_PRODUCTS_KEY)).thenReturn(null);

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultWhenPropertyValueIsNotNumeric() {
        when(configPropertyRepository.findByKey(MAX_PRODUCTS_KEY))
                .thenReturn(property("not-a-number"));

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultForBlankPropertyValue() {
        when(configPropertyRepository.findByKey(MAX_PRODUCTS_KEY)).thenReturn(property(" "));

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findByKey(MAX_PRODUCTS_KEY);
    }

    private ConfigPropertyDocument property(String value) {
        ConfigPropertyDocument property = new ConfigPropertyDocument(MAX_PRODUCTS_KEY);
        property.setValue(value);
        return property;
    }
}
