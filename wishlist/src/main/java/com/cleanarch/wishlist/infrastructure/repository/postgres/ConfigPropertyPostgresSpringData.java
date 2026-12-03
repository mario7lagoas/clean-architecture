package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.infrastructure.persistence.postgres.ConfigProperyEntityPostgres;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfigPropertyPostgresSpringData extends JpaRepository<ConfigProperyEntityPostgres, String> {

    ConfigProperyEntityPostgres findByNameKey(String nameKey);
}
