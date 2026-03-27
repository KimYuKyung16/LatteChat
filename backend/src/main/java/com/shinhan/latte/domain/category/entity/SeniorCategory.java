package com.shinhan.latte.domain.category.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shinhan.latte.domain.senior.entity.Senior;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Entity
@Getter
@Builder
@Slf4j
@AllArgsConstructor
@Table(name = "senior_category")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SeniorCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "senior_category_id", updatable = false)
    private Long seniorCategoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "senior_id", updatable = false)
    @NotNull
    private Senior senior;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", updatable = false)
    @NotNull
    private Category category;
}