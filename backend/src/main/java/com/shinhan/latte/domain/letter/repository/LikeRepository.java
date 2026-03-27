package com.shinhan.latte.domain.letter.repository;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.letter.entity.Like;
import com.shinhan.latte.domain.senior.entity.Senior;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeRepository extends JpaRepository<Like, Long> {

    boolean existsByJuniorAndLetterId(Junior junior, Long letterId);
    boolean existsBySeniorAndLetterId(Senior senior, Long letterId);

    Optional<Like> findByJuniorAndLetterId(Junior junior, Long letterId);

    Optional<Like> findBySeniorAndLetterId(Senior senior, Long letterId);
}
