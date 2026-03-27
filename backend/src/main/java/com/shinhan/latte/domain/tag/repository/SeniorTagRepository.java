package com.shinhan.latte.domain.tag.repository;

import com.shinhan.latte.domain.tag.entity.SeniorTag;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeniorTagRepository extends JpaRepository<SeniorTag, Long> {

    Optional<SeniorTag> findByName(String tagName);

    Collection<SeniorTag> findByNameContainingIgnoreCase(String keyword);
}
