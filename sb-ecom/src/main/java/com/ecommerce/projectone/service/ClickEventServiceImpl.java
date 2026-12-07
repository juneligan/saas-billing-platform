package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.ClickEvent;
import com.ecommerce.projectone.dto.ClickEventRequest;
import com.ecommerce.projectone.dto.ClickEventResponse;
import com.ecommerce.projectone.repository.ClickEventRepository;
import com.ecommerce.projectone.exception.ClickEventNotFoundException;
import com.ecommerce.projectone.exception.RelatedResourceNotFoundException;

import com.ecommerce.projectone.domain.UrlMapping;
import com.ecommerce.projectone.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class ClickEventServiceImpl implements ClickEventService {

    private final ClickEventRepository repository;
    private final UrlMappingRepository urlMappingRepository;

    public ClickEventServiceImpl(ClickEventRepository repository, UrlMappingRepository urlMappingRepository) {
        this.repository = repository;
        this.urlMappingRepository = urlMappingRepository;
    }

    @Override
    public List<ClickEventResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ClickEventResponse findById(Integer id) {
        return toResponse(findEntity(id));
    }

    @Override
    public ClickEventResponse create(ClickEventRequest request) {

        ClickEvent entity = new ClickEvent();
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public ClickEventResponse update(Integer id, ClickEventRequest request) {
        ClickEvent entity = findEntity(id);

        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public void delete(Integer id) {
        repository.delete(findEntity(id));
    }

    private ClickEvent findEntity(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ClickEventNotFoundException(id));
    }

    private void applyRequest(ClickEvent entity, ClickEventRequest request) {
        entity.setClickTimestamp(request.clickTimestamp());
        entity.setUrlMapping(request.urlMappingId() == null ? null : urlMappingRepository.findById(request.urlMappingId()).orElseThrow(() -> new RelatedResourceNotFoundException("UrlMapping", request.urlMappingId())));
    }

    private ClickEventResponse toResponse(ClickEvent entity) {
        return new ClickEventResponse(entity.getId(), entity.getClickTimestamp(), entity.getUrlMapping() == null ? null : entity.getUrlMapping().getId());
    }
}
