package com.ecommerce.projectone.repository;

import com.ecommerce.projectone.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CategoryRepository extends JpaRepository<Category, Long> {
}
