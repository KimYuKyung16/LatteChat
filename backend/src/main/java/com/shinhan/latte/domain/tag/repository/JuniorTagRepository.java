package com.shinhan.latte.domain.tag.repository;

import com.shinhan.latte.domain.tag.entity.JuniorTag;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JuniorTagRepository extends JpaRepository<JuniorTag, Long> {

    Collection<JuniorTag> findByNameContainingIgnoreCase(String keyword);

    Optional<JuniorTag> findByName(String tagName);
}
