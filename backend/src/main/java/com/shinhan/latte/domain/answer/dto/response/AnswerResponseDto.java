package com.shinhan.latte.domain.answer.dto.response;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record AnswerResponseDto(
    SeniorDetailDto seniorDetailDto,
    Long answerId,
    LocalDateTime createdAt,
    AnswerStatus answerStatus,
    String content
) {
    public static AnswerResponseDto from(Answer answer, SeniorDetailDto seniorDetailDto) {
        return AnswerResponseDto.builder()
            .seniorDetailDto(seniorDetailDto)
            .answerId(answer.getAnswerId())
            .content(answer.getContent())
            .answerStatus(answer.getAnswerStatus())
            .createdAt(answer.getCreatedAt())
            .build();
    }
}
