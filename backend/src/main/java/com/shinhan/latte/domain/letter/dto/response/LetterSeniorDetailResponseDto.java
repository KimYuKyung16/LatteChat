package com.shinhan.latte.domain.letter.dto.response;

import com.shinhan.latte.domain.answer.dto.response.AnswerResponseDto;
import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.Builder;

@Builder
public record LetterSeniorDetailResponseDto(
    JuniorDetailDto juniorDetailDto,
    LocalDateTime createdAt,
    int view,
    int heart,
    boolean isOpen,
    Keyword category,
    String image,
    String title,
    String content,
    Long daysLeft,
    LetterStatus letterStatus,
    LetterType letterType,
    List<String> answerType,
    AnswerResponseDto answerResponseDto


) {
    // entity -> dto 변환
    public static LetterSeniorDetailResponseDto from(Letter letter, Answer answer, JuniorDetailDto juniorDetailDto)
    {
        AnswerResponseDto answerResponseDto = null;

        long daysLeft = Long.MAX_VALUE;

        if (answer != null) {
            SeniorDetailDto seniorDetailDto = SeniorDetailDto.from(answer.getSenior());
            answerResponseDto = AnswerResponseDto.from(answer, seniorDetailDto);

            // 답변 상태에 따라 daysLeft 계산
            if (answer.getAnswerStatus() == AnswerStatus.ANSWERED
                || answer.getAnswerStatus() == AnswerStatus.ADOPTED
                || answer.getAnswerStatus() == AnswerStatus.MATCHED) {
                daysLeft = 0;
            } else if (answer.getReceiveTime() != null) {
                LocalDateTime expiresAt = answer.getReceiveTime().plusDays(2);
                daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiresAt.toLocalDate());
                if (daysLeft < 0) {
                    daysLeft = 0;
                }
            }
        }
        else {
            daysLeft = 0;
        }

        return LetterSeniorDetailResponseDto.builder()
            .juniorDetailDto(juniorDetailDto)
            .title(letter.getTitle())
            .content(letter.getContent())
            .daysLeft(daysLeft)
            .createdAt(letter.getCreatedAt())
            .isOpen(letter.isOpen())
            .answerType(letter.getAnswerType())
            .view(letter.getView())
            .heart(letter.getHeart())
            .letterStatus(letter.getLetterStatus())
            .letterType(letter.getLetterType())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .answerResponseDto(answerResponseDto)
            .build();
    }

}
