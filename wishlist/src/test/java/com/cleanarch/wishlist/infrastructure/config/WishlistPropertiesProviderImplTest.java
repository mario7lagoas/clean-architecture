package com.cleanarch.wishlist.infrastructure.config;

import com.cleanarch.wishlist.domain.repository.ConfigPropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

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

    @ParameterizedTest
    @MethodSource("maxProductsProperties")
    void shouldReturnConfiguredOrDefaultMaxProducts(String configuredValue, int expectedMaxProducts) {
        when(configPropertyRepository.findValueByKey(MAX_PRODUCTS_KEY))
                .thenReturn(configuredValue);

        int maxProducts = provider.getMaxProducts();

        assertEquals(expectedMaxProducts, maxProducts);
        verify(configPropertyRepository).findValueByKey(MAX_PRODUCTS_KEY);
    }

    private static Stream<Arguments> maxProductsProperties() {
        return Stream.of(
                Arguments.of("10", 10),
                Arguments.of("0", 0),
                Arguments.of(null, DEFAULT_MAX_PRODUCTS),
                Arguments.of("not-a-number", DEFAULT_MAX_PRODUCTS),
                Arguments.of(" ", DEFAULT_MAX_PRODUCTS),
                Arguments.of("2147483648", DEFAULT_MAX_PRODUCTS)
        );
    }
}
