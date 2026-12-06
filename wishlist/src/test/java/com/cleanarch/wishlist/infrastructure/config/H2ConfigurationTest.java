package com.cleanarch.wishlist.infrastructure.config;

import org.h2.tools.Server;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;

class H2ConfigurationTest {

    @Test
    void shouldCreateServerWithoutStartingIt() throws SQLException {
        Server server = new H2Configuration().h2Server();

        assertFalse(server.isRunning(false));
    }
}
