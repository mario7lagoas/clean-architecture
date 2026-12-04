package com.cleanarch.wishlist;

import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.infrastructure.repository.mongo.ConfigPropertyMongoSpringData;
import com.cleanarch.wishlist.infrastructure.repository.mongo.WishlistMongoSpringData;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
@ImportAutoConfiguration(
		exclude = {
				MongoAutoConfiguration.class,
				DataMongoAutoConfiguration.class,
				DataSourceAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class
		})
class WishlistApplicationTests {

	@MockitoBean
	private WishlistRepository wishlistRepository;

	@MockitoBean
	private WishlistPropertiesProvider wishlistPropertiesProvider;

	@MockitoBean
	private WishlistMongoSpringData wishlistMongoSpringData;

	@MockitoBean
	private ConfigPropertyMongoSpringData configPropertyMongoSpringData;

	@Test
	void contextLoads() {
	}

}
