package com.cleanarch.wishlist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@EnableJpaRepositories(basePackages = {
		"com.cleanarch.wishlist.infrastructure.repository.postgres",
		"com.cleanarch.wishlist.infrastructure.repository.h2"})
@EnableMongoRepositories(basePackages = "com.cleanarch.wishlist.infrastructure.repository.mongo")
@SpringBootApplication
public class WishlistApplication {

	public static void main(String[] args) {
		SpringApplication.run(WishlistApplication.class, args);
	}

}
