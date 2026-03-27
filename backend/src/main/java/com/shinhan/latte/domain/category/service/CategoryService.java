package com.shinhan.latte.domain.category.service;

import com.shinhan.latte.domain.category.dto.CategoryDto;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.category.entity.SeniorCategory;
import com.shinhan.latte.domain.category.repository.CategoryRepository;
import com.shinhan.latte.domain.category.repository.SeniorCategoryRepository;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final SeniorCategoryRepository seniorCategoryRepository;
    private final LetterRepository letterRepository;

    public void createCategory(Senior senior, CategoryDto categoryDto) {
        // 카테고리 없으면 생성
        Category category = categoryRepository.findByCategory(categoryDto.getCategory())
            .orElseGet(()-> {
                Category newCategory = Category.builder()
                    .category(categoryDto.getCategory())
                    .build();
               return categoryRepository.save(newCategory);
            });

        // 연관 테이블에 카테고리 & senior 정보 저장
        SeniorCategory seniorCategory = SeniorCategory.builder()
            .category(category)
            .senior(senior)
            .build();

        // 양방향 관계 설정
        senior.getSeniorCategories().add(seniorCategory);
        seniorCategoryRepository.save(seniorCategory);

    }

    public void saveCategory(Letter letter, Keyword category) {

        Category category1 = categoryRepository.findByCategory(category)
            .orElseGet(()-> {
                Category newCategory = Category.builder()
                    .category(category)
                    .build();
               return categoryRepository.save(newCategory);
            });

        // letter에 연관관계 설정
        letter.assignCategory(category1);
    }
}
