package com.cleanarch.wishlist.infrastructure.repository.postgres;

import com.cleanarch.wishlist.infrastructure.persistence.postgres.ConfigProperyEntityPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigPropertyPostgresRepositoryImplTest {

    private static final String PROPERTY_KEY = "wishlist.maxProducts";

    @Mock
    private ConfigPropertyPostgresSpringData postgresRepository;

    private ConfigPropertyPostgresRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new ConfigPropertyPostgresRepositoryImpl(postgresRepository);
    }

    @Test
    void shouldReturnValueFromPropertyEntity() {
        ConfigProperyEntityPostgres entity = new ConfigProperyEntityPostgres();
        ReflectionTestUtils.setField(entity, "valueKey", "10");
        when(postgresRepository.findByNameKey(PROPERTY_KEY)).thenReturn(entity);

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertEquals("10", result);
        verify(postgresRepository).findByNameKey(PROPERTY_KEY);
    }

    @Test
    void shouldReturnNullWhenPropertyEntityIsMissing() {
        when(postgresRepository.findByNameKey(PROPERTY_KEY)).thenReturn(null);

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertNull(result);
        verify(postgresRepository).findByNameKey(PROPERTY_KEY);
    }
}
