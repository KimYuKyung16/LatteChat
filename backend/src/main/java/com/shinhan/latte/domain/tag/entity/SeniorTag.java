package com.shinhan.latte.domain.tag.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SeniorTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seniorTagId;

    @Column(unique = true, nullable = false)
    private String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SeniorTag seniorTag)) return false;
        return Objects.equals(name, seniorTag.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
