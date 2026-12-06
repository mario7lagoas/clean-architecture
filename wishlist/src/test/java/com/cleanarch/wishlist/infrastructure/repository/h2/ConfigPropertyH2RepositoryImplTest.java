package com.cleanarch.wishlist.infrastructure.repository.h2;

import com.cleanarch.wishlist.infrastructure.persistence.h2.ConfigPropertyEntityH2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigPropertyH2RepositoryImplTest {

    private static final String PROPERTY_KEY = "wishlist.maxProducts";

    @Mock
    private ConfigPropertyH2SpringData h2Repository;

    private ConfigPropertyH2RepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new ConfigPropertyH2RepositoryImpl(h2Repository);
    }

    @Test
    void shouldReturnValueFromPropertyEntity() {
        ConfigPropertyEntityH2 entity = mock(ConfigPropertyEntityH2.class);
        when(h2Repository.findByNameKey(PROPERTY_KEY)).thenReturn(entity);
        when(entity.getValueKey()).thenReturn("10");

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertEquals("10", result);
        verify(h2Repository).findByNameKey(PROPERTY_KEY);
        verify(entity).getValueKey();
    }

    @Test
    void shouldReturnNullWhenPropertyEntityIsMissing() {
        when(h2Repository.findByNameKey(PROPERTY_KEY)).thenReturn(null);

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertNull(result);
        verify(h2Repository).findByNameKey(PROPERTY_KEY);
    }
}
