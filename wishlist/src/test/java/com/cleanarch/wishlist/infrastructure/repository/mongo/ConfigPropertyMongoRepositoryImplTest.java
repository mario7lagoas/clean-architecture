package com.cleanarch.wishlist.infrastructure.repository.mongo;

import com.cleanarch.wishlist.infrastructure.persistence.ConfigPropertyDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigPropertyMongoRepositoryImplTest {

    private static final String PROPERTY_KEY = "wishlist.maxProducts";

    @Mock
    private ConfigPropertyMongoSpringData mongoRepository;

    private ConfigPropertyMongoRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new ConfigPropertyMongoRepositoryImpl(mongoRepository);
    }

    @Test
    void shouldReturnValueFromPropertyDocument() {
        ConfigPropertyDocument document = new ConfigPropertyDocument(PROPERTY_KEY);
        document.setValue("10");
        when(mongoRepository.findByKey(PROPERTY_KEY)).thenReturn(document);

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertEquals("10", result);
        verify(mongoRepository).findByKey(PROPERTY_KEY);
    }

    @Test
    void shouldReturnNullWhenPropertyDocumentIsMissing() {
        when(mongoRepository.findByKey(PROPERTY_KEY)).thenReturn(null);

        String result = repository.findValueByKey(PROPERTY_KEY);

        assertNull(result);
        verify(mongoRepository).findByKey(PROPERTY_KEY);
    }
}
