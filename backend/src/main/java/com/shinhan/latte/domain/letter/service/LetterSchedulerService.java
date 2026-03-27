package com.shinhan.latte.domain.letter.service;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.answer.repository.AnswerRepository;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.letter.repository.LetterHistoryRepository;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.redis.DistributedLock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class LetterSchedulerService {

    private final LetterRepository letterRepository;
    private final SeniorRepository seniorRepository;
    private final LetterHistoryRepository letterHistoryRepository;
    private final AnswerRepository answerRepository;

    @Transactional
    @Scheduled(cron = "0 00 2 * * *") // 매일 새벽 2시에 실행
    public void removeUnansweredLetters() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(3);

        // 3일 동안 답변 없는 Answer 찾기
        List<Answer> expiredAnswers = answerRepository.findByAnswerStatusInAndCreatedAtBefore(
            Arrays.asList(AnswerStatus.WAITING, AnswerStatus.SAVED),
            cutoff
        );

        for (Answer answer : expiredAnswers) {
            Senior senior = answer.getSenior();
            Letter letter = answer.getLetter();

            // senior <-> letter 관계 해제
            senior.unselectLetter(letter);

            // answer 삭제
            answerRepository.delete(answer);

            // 보너스 사연 지정
            letter.updateType(LetterType.BONUS);

        }
    }
}
