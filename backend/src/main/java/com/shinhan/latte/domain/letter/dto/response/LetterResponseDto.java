package com.shinhan.latte.domain.letter.dto.response;

import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.answer.entity.Answer;
import java.time.LocalDateTime;
import lombok.Builder;
import org.springframework.data.redis.core.RedisTemplate;

// List 목록 보여줄때
@Builder
public record LetterResponseDto(
    Long letterId,
    Long juniorId,
    String juniorName,
    LetterStatus letterStatus,
    AnswerStatus answerStatus,
    String title,
    String content,
    String image,
    Keyword category,
    LetterType letterType,
    int view,
    int heart,
    boolean liked,
    LocalDateTime createAt,
    boolean isNew,
    boolean isAnswer,
    boolean isAdopt
) {
    public static LetterResponseDto from(Letter letter)
    {
        return LetterResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(letter.getJunior() != null ? letter.getJunior().getJuniorId() : null)
            .juniorName(letter.getJunior() != null ? letter.getJunior().getName() : null)
            .title(letter.getTitle())
            .letterStatus(letter.getLetterStatus())
            .letterType(letter.getLetterType())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .createAt(letter.getCreatedAt())
            .build();
    }
    // entity -> dto 변환
    public static LetterResponseDto from(Letter letter, Junior junior, boolean isAnswer)
    {
        return LetterResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(junior.getJuniorId())
            .juniorName(junior.getName())
            .title(letter.getTitle())
            .letterStatus(letter.getLetterStatus())
            .letterType(letter.getLetterType())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .isAnswer(isAnswer)
            .category(letter.getCategory().getCategory())
            .createAt(letter.getCreatedAt())
            .build();
    }
    public static LetterResponseDto from(Letter letter, Senior senior, boolean isNew, boolean isAdopt)
    {
        // 요청한 Senior가 작성한 Answer 찾기
        AnswerStatus seniorAnswerStatus = letter.getAnswer().stream()
            .filter(a -> a.getSenior().equals(senior))
            .map(Answer::getAnswerStatus)
            .findFirst()
            .orElse(null);

        return LetterResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(letter.getJunior() != null ? letter.getJunior().getJuniorId() : null)
            .juniorName(letter.getJunior() != null ? letter.getJunior().getName() : null)
            .title(letter.getTitle())
            .letterStatus(letter.getLetterStatus())
            .letterType(letter.getLetterType())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .createAt(letter.getCreatedAt())
            .answerStatus(seniorAnswerStatus)
            .isNew(isNew)
            .isAdopt(isAdopt)
            .build();
    }

    public static LetterResponseDto from(Letter letter, boolean liked) {
        return LetterResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(letter.getJunior() != null ? letter.getJunior().getJuniorId() : null)
            .juniorName(letter.getJunior() != null ? letter.getJunior().getName() : null)
            .title(letter.getTitle())
            .letterStatus(letter.getLetterStatus())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .createAt(letter.getCreatedAt())
            .liked(liked)
            .build();

    }

}
