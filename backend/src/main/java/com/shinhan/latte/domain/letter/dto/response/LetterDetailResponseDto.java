package com.shinhan.latte.domain.letter.dto.response;

import com.shinhan.latte.domain.answer.dto.response.AnswerResponseDto;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Builder;

// 답변까지만 보여줄 때 (보관함)
@Builder
public record LetterDetailResponseDto(
    JuniorDetailDto juniorDetailDto,
    LocalDateTime createdAt,
    int view,
    int heart,
    boolean isOpen,
    Keyword category,
    String image,
    List<String> answerType,
    String title,
    String content,
    LetterStatus letterStatus,
    LetterType letterType,
    List<AnswerResponseDto> answerResponseDto

) {
    // entity -> dto 변환
    public static LetterDetailResponseDto from(Letter letter, JuniorDetailDto juniorDetailDto)
    {
        // Answer 리스트를 DTO 리스트로 변환
        List<AnswerResponseDto> answerResponseDto = letter.getAnswer().stream()
            .filter(answer -> answer.getAnswerStatus() != AnswerStatus.WAITING && answer.getAnswerStatus() != AnswerStatus.SAVED)
            .map(answer -> {
                SeniorDetailDto seniorDetailDto = SeniorDetailDto.from(answer.getSenior());
                return AnswerResponseDto.from(answer, seniorDetailDto);
            })
            .toList();

        return LetterDetailResponseDto.builder()
            .juniorDetailDto(juniorDetailDto)
            .title(letter.getTitle())
            .content(letter.getContent())
            .createdAt(letter.getCreatedAt())
            .answerType(letter.getAnswerType())
            .isOpen(letter.isOpen())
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
