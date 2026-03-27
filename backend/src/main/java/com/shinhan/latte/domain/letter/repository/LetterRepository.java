package com.shinhan.latte.domain.letter.repository;

import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.senior.entity.Senior;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LetterRepository extends JpaRepository<Letter,Long> {

    // 청년층 카테고리 전체글 조회
    Page<Letter> findByJuniorAndCategory(
        Junior junior,
        Category category,
        Pageable pageable
    );

    // 중장년층 카테고리 전체글 조회
    Page<Letter> findBySeniorLetters_SeniorAndCategory(
        Senior senior,
        Category category,
        Pageable pageable
    );

    // writing이면 최신순 조회
    // 아닌 애들은 최신순 조회하되 send 후 24시간 지나면 사라짐
    @Query("SELECT l FROM Letter l " +
        "WHERE l.junior.juniorId = :juniorId " +
        "AND (l.letterStatus IN (com.shinhan.latte.domain.letter.entity.LetterStatus.WRITING)" +
        "OR l.postAt > :cutoffTime) " +
        "ORDER BY l.createTime DESC")
    List<Letter> findTop5ByJuniorIdExcludingExpiredAnswers(
        @Param("juniorId") Long juniorId,
        @Param("cutoffTime") LocalDateTime cutoffTime,
        Pageable pageable
    );

    // 특정 Senior의 WAITING, SAVED 상태 사연 개수를 카운트
//    @Query("SELECT COUNT(l) FROM Letter l WHERE l.senior.seniorId = :seniorId " +
//        "AND l.answerStatus IN (com.shinhan.latte.domain.letter.entity.AnswerStatus.WAITING, com.shinhan.latte.domain.letter.entity.AnswerStatus.SAVED)")
//    int countBySeniorIdAndAnswerStatusIn(@Param("seniorId") Long seniorId);

//    @Query("""
//    SELECT l FROM Letter l
//    WHERE l.answerStatus IN :status
//      AND l.receiveTime <= :cutoffTime
//""")
//    List<Letter> findUnansweredLetters(
//        @Param("status") List<AnswerStatus> status,
//        @Param("cutoffTime") LocalDateTime cutoffTime
//    );

    Page<Letter> findByJunior(Junior junior, Pageable pageable);

    Page<Letter> findBySeniorLetters_Senior(Senior senior, Pageable pageable);

    @Query("""
    SELECT DISTINCT l
    FROM Letter l
    JOIN l.seniorLetters sl
    JOIN l.answer a
    WHERE sl.senior = :senior
      AND a.answerStatus = :status
""")
    Page<Letter> findBySeniorWithAnswerStatus(
        @Param("senior") Senior senior,
        @Param("status") AnswerStatus status,
        Pageable pageable
    );

    @Query("""
    SELECT DISTINCT l
    FROM Letter l
    JOIN l.seniorLetters sl
    JOIN l.answer a
    WHERE sl.senior = :senior
      AND a.answerStatus IN :statuses
""")
    Page<Letter> findBySeniorWithAnswerStatusIn(
        @Param("senior") Senior senior,
        @Param("statuses") List<AnswerStatus> statuses,
        Pageable pageable
    );

    // 중장년측 카테고리 & 답변 상태별(여러개) 조회
    @Query("""
    SELECT DISTINCT l
    FROM Letter l
    JOIN l.seniorLetters sl
    JOIN l.answer a
    WHERE sl.senior = :senior
      AND a.answerStatus IN :statuses
      AND l.category = :category
""")
    Page<Letter> findBySeniorWithAnswerStatusInAndCategory(
        @Param("senior") Senior senior,
        @Param("statuses") List<AnswerStatus> statuses,
        @Param("category") Category category,
        Pageable pageable
    );

    // 중장년측 카테고리 & 답변 상태별 조회
    @Query("""
    SELECT DISTINCT l
    FROM Letter l
    JOIN l.seniorLetters sl
    JOIN l.answer a
    WHERE sl.senior = :senior
      AND a.answerStatus = :status
      AND l.category = :category
""")
    Page<Letter> findBySeniorWithAnswerStatusAndCategory(
        @Param("senior") Senior senior,
        @Param("status") AnswerStatus status,
        @Param("category") Category category,
        Pageable pageable
    );
    // 사연 상태에 따른 필터링
    Page<Letter> findByJuniorAndLetterStatus(
        Junior junior,
        LetterStatus letterStatus,
        Pageable pageable);

    // 사연 상태에 따른 필터링
    Page<Letter> findByJuniorAndLetterStatusIn(
        Junior junior,
        List<LetterStatus> included,
        Pageable pageable);

    Page<Letter> findByJuniorAndLetterStatusAndCategory(
        Junior junior,
        LetterStatus letterStatus,
        Category category,
        Pageable pageable);

    Page<Letter> findByJuniorAndLetterStatusInAndCategory(
        Junior junior,
        List<LetterStatus> included,
        Category category,
        Pageable pageable);

    Page<Letter> findByLetterStatusInAndIsOpen(
        List<LetterStatus> included,
        boolean isOpen,
        Pageable pageable);

    Page<Letter> findByCategoryAndLetterStatusInAndIsOpen(
        Category category,
        List<LetterStatus> included,
        boolean isOpen,
        Pageable pageable);

    Page<Letter> findByCategory_CategoryInAndLetterStatusIn(
        Set<Keyword> categories,
        List<LetterStatus> included,
        Pageable pageable);
}
