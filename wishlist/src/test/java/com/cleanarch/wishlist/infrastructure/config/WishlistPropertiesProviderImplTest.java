package com.cleanarch.wishlist.infrastructure.config;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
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
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY)).thenReturn("10");

        int maxProducts = provider.getMaxProducts();

        assertEquals(10, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnConfiguredZeroMaxProducts() {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY)).thenReturn("0");

        int maxProducts = provider.getMaxProducts();

        assertEquals(0, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultWhenPropertyIsMissing() {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY)).thenReturn(null);

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultWhenPropertyValueIsNotNumeric() {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY))
                .thenReturn("not-a-number");

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultForBlankPropertyValue() {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY)).thenReturn(" ");

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    @Test
    void shouldReturnDefaultWhenPropertyValueExceedsIntegerRange() {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY))
                .thenReturn("2147483648");

        int maxProducts = provider.getMaxProducts();

        assertEquals(DEFAULT_MAX_PRODUCTS, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }
}
