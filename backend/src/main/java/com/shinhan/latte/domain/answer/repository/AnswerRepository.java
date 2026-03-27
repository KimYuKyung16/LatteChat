package com.shinhan.latte.domain.answer.repository;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.senior.entity.Senior;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    Answer findBySeniorAndLetter(Senior senior, Letter letter);
    List<Answer> findByAnswerStatusInAndCreatedAtBefore(
        List<AnswerStatus> statuses,
        LocalDateTime cutoff
    );
}
