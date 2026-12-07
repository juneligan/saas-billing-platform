package com.ecommerce.projectone.service;

import com.ecommerce.projectone.dto.ClickEventRequest;
import com.ecommerce.projectone.dto.ClickEventResponse;
import java.util.List;


public interface ClickEventService {
    List<ClickEventResponse> findAll();
    ClickEventResponse findById(Integer id);
    ClickEventResponse create(ClickEventRequest request);
    ClickEventResponse update(Integer id, ClickEventRequest request);
    void delete(Integer id);
}
