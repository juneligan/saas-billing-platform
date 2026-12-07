package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.ClickEvent;
import com.ecommerce.projectone.dto.ClickEventRequest;
import com.ecommerce.projectone.dto.ClickEventResponse;
import com.ecommerce.projectone.repository.ClickEventRepository;
import com.ecommerce.projectone.exception.ClickEventNotFoundException;
import com.ecommerce.projectone.exception.RelatedResourceNotFoundException;

import com.ecommerce.projectone.repository.UrlMappingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;

import com.ecommerce.projectone.domain.UrlMapping;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClickEventServiceImplTest {

    private static final Integer ID = 1;

    @Mock
    private ClickEventRepository repository;
    @Mock
    private UrlMappingRepository urlMappingRepository;

    @InjectMocks
    private ClickEventServiceImpl service;

    @Test
    void findAllMapsEntitiesToResponses() {
        ClickEvent entity = entity();
        when(repository.findAll()).thenReturn(List.of(entity));

        List<ClickEventResponse> result = service.findAll();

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

        ClickEventNotFoundException exception =
                assertThrows(ClickEventNotFoundException.class, () -> service.findById(ID));

        assertEquals("CLICK_EVENT_NOT_FOUND", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }

    @Test
    void createSavesRequestFields() {
        ClickEventRequest request = request();
        when(urlMappingRepository.findById(request.urlMappingId())).thenReturn(Optional.of(urlMappingTarget()));
        when(repository.save(any(ClickEvent.class))).thenAnswer(invocation -> {
            ClickEvent saved = invocation.getArgument(0);
            saved.setId(ID);
            return saved;
        });

        ClickEventResponse result = service.create(request);

        assertEquals(ID, result.id());
        assertEquals(request.clickTimestamp(), result.clickTimestamp());
        assertEquals(request.urlMappingId(), result.urlMappingId());
        verify(repository).save(any(ClickEvent.class));
    }

    @Test
    void createRejectsUnknownUrlMapping() {
        ClickEventRequest request = request();

        when(urlMappingRepository.findById(request.urlMappingId()))
                .thenReturn(Optional.empty());

        RelatedResourceNotFoundException exception = assertThrows(
                RelatedResourceNotFoundException.class, () -> service.create(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
        verify(repository, never()).save(any(ClickEvent.class));
    }



    @Test
    void updateChangesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.save(any(ClickEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ClickEventRequest request = request();
        when(urlMappingRepository.findById(request.urlMappingId())).thenReturn(Optional.of(urlMappingTarget()));

        ClickEventResponse result = service.update(ID, request);

        assertEquals(ID, result.id());
        assertEquals(request.clickTimestamp(), result.clickTimestamp());
        assertEquals(request.urlMappingId(), result.urlMappingId());
        verify(repository).save(any(ClickEvent.class));
    }

    @Test
    void deleteRemovesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        service.delete(ID);

        verify(repository).delete(any(ClickEvent.class));
    }

    private ClickEventRequest request() {
        return new ClickEventRequest(java.time.LocalDateTime.of(2026, 1, 1, 0, 0), 1);
    }

    private ClickEvent entity() {
        ClickEvent entity = new ClickEvent();
        entity.setId(ID);
        entity.setUrlMapping(urlMappingTarget());

        entity.setClickTimestamp(request().clickTimestamp());
        return entity;
    }
    private UrlMapping urlMappingTarget() {
        UrlMapping target = new UrlMapping();
        target.setId(1);
        return target;
    }
}
