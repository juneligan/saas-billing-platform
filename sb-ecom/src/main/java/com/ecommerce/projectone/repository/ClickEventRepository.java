package com.ecommerce.projectone.repository;

import com.ecommerce.projectone.domain.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Integer> {

}
