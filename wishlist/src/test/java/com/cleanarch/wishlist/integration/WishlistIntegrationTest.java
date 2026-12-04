package com.cleanarch.wishlist.integration;

import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.config.WishlistConfig;
import com.cleanarch.wishlist.infrastructure.web.controller.WishlistController;
import com.cleanarch.wishlist.infrastructure.web.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@ImportAutoConfiguration(
        exclude = {
                MongoAutoConfiguration.class,
                DataMongoAutoConfiguration.class
        })
class WishlistIntegrationTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final String PRODUCT_ID = "product-1";

    @LocalServerPort
    private int port;

    private final Map<String, Wishlist> wishlists = new ConcurrentHashMap<>();
    private RestClient restClient;

    @MockitoBean
    private WishlistRepository wishlistRepository;

    @MockitoBean
    private WishlistPropertiesProvider wishlistPropertiesProvider;

    @BeforeEach
    void setUp() {
        wishlists.clear();
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        when(wishlistRepository.findByCustomerId(anyString()))
                .thenAnswer(invocation ->
                        Optional.ofNullable(wishlists.get(invocation.getArgument(0, String.class))));
        doAnswer(invocation -> {
            Wishlist wishlist = invocation.getArgument(0);
            wishlists.put(wishlist.getCustomerId(), wishlist);
            return null;
        }).when(wishlistRepository).save(any(Wishlist.class));
        when(wishlistPropertiesProvider.getMaxProducts()).thenReturn(3);
    }

    @Test
    void shouldAddProductAndReturnItWhenWishlistIsRetrieved() {
        var addResponse = restClient.post()
                .uri("/api/wishlists/{customerId}/products/{productId}", CUSTOMER_ID, PRODUCT_ID)
                .retrieve()
                .toBodilessEntity();

        assertThat(addResponse.getStatusCode().value()).isEqualTo(201);

        Map<String, Object> response = restClient.get()
                .uri("/api/wishlists/{customerId}/products", CUSTOMER_ID)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        assertThat(response)
                .isNotNull()
                .containsEntry("message", "Success")
                .containsEntry("status", 200)
                .containsKey("data")
                .extractingByKey("data")
                .isInstanceOfSatisfying(Map.class, data ->
                        assertThat(data).containsEntry("product_ids", List.of(PRODUCT_ID)));
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            MongoAutoConfiguration.class,
            DataMongoAutoConfiguration.class,
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class
    })
    @Import({
            WishlistController.class,
            GlobalExceptionHandler.class,
            WishlistConfig.class
    })
    static class TestApplication {
    }
}
