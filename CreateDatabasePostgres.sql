-- Database: wishlist

-- DROP DATABASE IF EXISTS wishlist;

CREATE DATABASE wishlist
    WITH
    OWNER = wishlist
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    LOCALE_PROVIDER = 'libc'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1
    IS_TEMPLATE = False;

CREATE TABLE wishlists(
	id	BIGSERIAL PRIMARY KEY,
	customer_id VARCHAR(255) NOT NULL
);

CREATE TABLE wishlist_products(
	wishlist_id BIGINT NOT NULL,
	product_id VARCHAR(255) NOT NULL,
	PRIMARY KEY (wishlist_id, product_id),
	CONSTRAINT fk_wishlist_products_wishlist
		FOREIGN KEY (wishlist_id)
			REFERENCES wishlists (id)
			ON DELETE CASCADE
);

CREATE TABLE wishlist_product_notes(
	wishlist_id BIGINT NOT NULL,
	product_id VARCHAR(255) NOT NULL,
	note VARCHAR(255),
	PRIMARY KEY (wishlist_id, product_id),
	CONSTRAINT fk_wishlist_product_notes_wishlist
		FOREIGN KEY (wishlist_id) REFERENCES wishlists (id) ON DELETE CASCADE,
	CONSTRAINT  fk_wishlist_product_notes_wishlist_products
		FOREIGN KEY (wishlist_id, product_id)
		REFERENCES wishlist_products(wishlist_id, product_id)
		ON DELETE CASCADE		
);

CREATE TABLE config_properties(
	name_key	VARCHAR(255) PRIMARY KEY,
	value_key	VARCHAR(255)
)
	
	