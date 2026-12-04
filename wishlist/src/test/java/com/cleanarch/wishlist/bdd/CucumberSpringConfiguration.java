package com.cleanarch.wishlist.bdd;

import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.repository.mongo.ConfigPropertyMongoSpringData;
import com.cleanarch.wishlist.infrastructure.repository.mongo.WishlistMongoSpringData;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@CucumberContextConfiguration
@SpringBootTest
@ActiveProfiles("test")
@ImportAutoConfiguration(
        exclude = {
                MongoAutoConfiguration.class,
                DataMongoAutoConfiguration.class,
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class
        })
public class CucumberSpringConfiguration {

    @MockitoBean
    private WishlistRepository wishlistRepository;

    @MockitoBean
    private WishlistPropertiesProvider wishlistPropertiesProvider;

    @MockitoBean
    private WishlistMongoSpringData wishlistMongoSpringData;

    @MockitoBean
    private ConfigPropertyMongoSpringData configPropertyMongoSpringData;
}
