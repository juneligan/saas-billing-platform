package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.UrlMapping;
import com.ecommerce.projectone.dto.UrlMappingRequest;
import com.ecommerce.projectone.dto.UrlMappingResponse;
import com.ecommerce.projectone.repository.UrlMappingRepository;
import com.ecommerce.projectone.exception.UrlMappingNotFoundException;
import com.ecommerce.projectone.exception.RelatedResourceNotFoundException;
import com.ecommerce.projectone.exception.UrlMappingDuplicateResourceException;
import com.ecommerce.projectone.domain.User;
import com.ecommerce.projectone.domain.ClickEvent;
import com.ecommerce.projectone.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class UrlMappingServiceImpl implements UrlMappingService {

    private final UrlMappingRepository repository;
    private final UserRepository userRepository;

    public UrlMappingServiceImpl(UrlMappingRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public List<UrlMappingResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public UrlMappingResponse findById(Integer id) {
        return toResponse(findEntity(id));
    }

    @Override
    public UrlMappingResponse create(UrlMappingRequest request) {
        if (request.originalUrl() != null
                && repository.existsByOriginalUrl(request.originalUrl())) {
            throw new UrlMappingDuplicateResourceException("originalUrl");
        }
        if (request.shortUrl() != null
                && repository.existsByShortUrl(request.shortUrl())) {
            throw new UrlMappingDuplicateResourceException("shortUrl");
        }
        UrlMapping entity = new UrlMapping();
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public UrlMappingResponse update(Integer id, UrlMappingRequest request) {
        UrlMapping entity = findEntity(id);
        if (request.originalUrl() != null
                && repository.existsByOriginalUrlAndIdNot(request.originalUrl(), id)) {
            throw new UrlMappingDuplicateResourceException("originalUrl");
        }
        if (request.shortUrl() != null
                && repository.existsByShortUrlAndIdNot(request.shortUrl(), id)) {
            throw new UrlMappingDuplicateResourceException("shortUrl");
        }
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public void delete(Integer id) {
        repository.delete(findEntity(id));
    }

    private UrlMapping findEntity(Integer id) {
        return repository.findById(id).orElseThrow(() -> new UrlMappingNotFoundException(id));
    }

    private void applyRequest(UrlMapping entity, UrlMappingRequest request) {
        entity.setOriginalUrl(request.originalUrl());
        entity.setShortUrl(request.shortUrl());
        entity.setClickCount(request.clickCount());
        entity.setCreatedAt(request.createdAt());
        entity.setUpdatedAt(request.updatedAt());
        entity.setUser(request.userId() == null ? null : userRepository.findById(request.userId()).orElseThrow(() -> new RelatedResourceNotFoundException("User", request.userId())));
    }

    private UrlMappingResponse toResponse(UrlMapping entity) {
        return new UrlMappingResponse(entity.getId(), entity.getOriginalUrl(), entity.getShortUrl(), entity.getClickCount(), entity.getCreatedAt(), entity.getUpdatedAt(), entity.getUser() == null ? null : entity.getUser().getId(), entity.getClickEvents().stream().map(ClickEvent::getId).toList());
    }
}
