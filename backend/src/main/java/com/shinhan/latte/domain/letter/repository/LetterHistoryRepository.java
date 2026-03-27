package com.shinhan.latte.domain.letter.repository;

import com.shinhan.latte.domain.letter.entity.LetterHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LetterHistoryRepository extends JpaRepository<LetterHistory, Long> {

}
