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
public class JuniorTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long juniorTagId;

    @Column(unique = true, nullable = false)
    private String name;

    // equals, hashCode는 name 기준으로 작성하면 ManyToMany Set에서 중복 방지 가능
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JuniorTag juniorTag)) return false;
        return Objects.equals(name, juniorTag.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}