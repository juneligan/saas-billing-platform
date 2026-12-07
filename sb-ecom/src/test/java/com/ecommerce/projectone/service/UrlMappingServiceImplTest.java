package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.UrlMapping;
import com.ecommerce.projectone.dto.UrlMappingRequest;
import com.ecommerce.projectone.dto.UrlMappingResponse;
import com.ecommerce.projectone.repository.UrlMappingRepository;
import com.ecommerce.projectone.exception.UrlMappingNotFoundException;
import com.ecommerce.projectone.exception.RelatedResourceNotFoundException;
import com.ecommerce.projectone.exception.UrlMappingDuplicateResourceException;
import com.ecommerce.projectone.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import com.ecommerce.projectone.domain.ClickEvent;
import com.ecommerce.projectone.domain.User;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlMappingServiceImplTest {

    private static final Integer ID = 1;

    @Mock
    private UrlMappingRepository repository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UrlMappingServiceImpl service;

    @Test
    void findAllMapsEntitiesToResponses() {
        UrlMapping entity = entity();
        when(repository.findAll()).thenReturn(List.of(entity));

        List<UrlMappingResponse> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals(ID, result.getFirst().id());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsResponse() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        assertEquals(ID, service.findById(ID).id());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        UrlMappingNotFoundException exception =
                assertThrows(UrlMappingNotFoundException.class, () -> service.findById(ID));

        assertEquals("URL_MAPPING_NOT_FOUND", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }

    @Test
    void createSavesRequestFields() {
        UrlMappingRequest request = request();
        when(userRepository.findById(request.userId())).thenReturn(Optional.of(userTarget()));
        when(repository.save(any(UrlMapping.class))).thenAnswer(invocation -> {
            UrlMapping saved = invocation.getArgument(0);
            saved.setId(ID);
            return saved;
        });

        UrlMappingResponse result = service.create(request);

        assertEquals(ID, result.id());
        assertEquals(request.originalUrl(), result.originalUrl());
        assertEquals(request.shortUrl(), result.shortUrl());
        assertEquals(request.clickCount(), result.clickCount());
        assertEquals(request.createdAt(), result.createdAt());
        assertEquals(request.updatedAt(), result.updatedAt());
        assertEquals(request.userId(), result.userId());
        verify(repository).save(any(UrlMapping.class));
    }

    @Test
    void createRejectsUnknownUser() {
        UrlMappingRequest request = request();

        when(userRepository.findById(request.userId()))
                .thenReturn(Optional.empty());

        RelatedResourceNotFoundException exception = assertThrows(
                RelatedResourceNotFoundException.class, () -> service.create(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void createRejectsDuplicateOriginalurl() {
        UrlMappingRequest request = request();
        when(repository.existsByOriginalUrl(request.originalUrl())).thenReturn(true);

        UrlMappingDuplicateResourceException exception =
                assertThrows(UrlMappingDuplicateResourceException.class, () -> service.create(request));

        assertEquals("URL_MAPPING_DUPLICATE_RESOURCE", exception.getCode());
        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void updateRejectsDuplicateOriginalurlOnAnotherEntity() {
        UrlMappingRequest request = request();
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.existsByOriginalUrlAndIdNot(request.originalUrl(), ID))
                .thenReturn(true);

        assertThrows(UrlMappingDuplicateResourceException.class, () -> service.update(ID, request));

        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void createRejectsDuplicateShorturl() {
        UrlMappingRequest request = request();
        when(repository.existsByShortUrl(request.shortUrl())).thenReturn(true);

        UrlMappingDuplicateResourceException exception =
                assertThrows(UrlMappingDuplicateResourceException.class, () -> service.create(request));

        assertEquals("URL_MAPPING_DUPLICATE_RESOURCE", exception.getCode());
        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void updateRejectsDuplicateShorturlOnAnotherEntity() {
        UrlMappingRequest request = request();
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.existsByShortUrlAndIdNot(request.shortUrl(), ID))
                .thenReturn(true);

        assertThrows(UrlMappingDuplicateResourceException.class, () -> service.update(ID, request));

        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void updateChangesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.save(any(UrlMapping.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UrlMappingRequest request = request();
        when(userRepository.findById(request.userId())).thenReturn(Optional.of(userTarget()));

        UrlMappingResponse result = service.update(ID, request);

        assertEquals(ID, result.id());
        assertEquals(request.originalUrl(), result.originalUrl());
        assertEquals(request.shortUrl(), result.shortUrl());
        assertEquals(request.clickCount(), result.clickCount());
        assertEquals(request.createdAt(), result.createdAt());
        assertEquals(request.updatedAt(), result.updatedAt());
        assertEquals(request.userId(), result.userId());
        verify(repository).save(any(UrlMapping.class));
    }

    @Test
    void deleteRemovesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        service.delete(ID);

        verify(repository).delete(any(UrlMapping.class));
    }

    private UrlMappingRequest request() {
        return new UrlMappingRequest("originalUrl", "shortUrl", 1, java.time.LocalDateTime.of(2026, 1, 1, 0, 0), java.time.LocalDateTime.of(2026, 1, 1, 0, 0), UUID.fromString("00000000-0000-0000-0000-000000000002"));
    }

    private UrlMapping entity() {
        UrlMapping entity = new UrlMapping();
        entity.setId(ID);
        entity.setUser(userTarget());
        entity.setClickEvents(new ArrayList<>());
        entity.setOriginalUrl(request().originalUrl());
        entity.setShortUrl(request().shortUrl());
        entity.setClickCount(request().clickCount());
        entity.setCreatedAt(request().createdAt());
        entity.setUpdatedAt(request().updatedAt());
        return entity;
    }
    private User userTarget() {
        User target = new User();
        target.setId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
        return target;
    }
}
