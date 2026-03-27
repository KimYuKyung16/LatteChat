package com.shinhan.latte.domain.category.repository;

import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCategory(Keyword category);
}