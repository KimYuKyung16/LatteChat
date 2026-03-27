package com.shinhan.latte.domain.letter.dto.response;

import com.shinhan.latte.domain.answer.dto.response.AnswerResponseDto;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.comment.dto.response.CommentResponseDto;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

// 댓글 포함 모든 정보 보여줄 때
@Builder
public record LetterAllResponseDto(
    JuniorDetailDto juniorDetailDto,
    LocalDateTime createdAt,
    int view,
    int heart,
    Keyword category,
    String image,
    String title,
    String content,
    long totalComments,
    LetterStatus letterStatus,
    AnswerResponseDto answerResponseDto,
    boolean liked
) {
    public static LetterAllResponseDto from(Letter letter, long totalComments, JuniorDetailDto juniorDetailDto, AnswerResponseDto answerResponseDto, boolean liked)
    {
        return LetterAllResponseDto.builder()
            .juniorDetailDto(juniorDetailDto)
            .title(letter.getTitle())
            .content(letter.getContent())
            .createdAt(letter.getCreatedAt())
            .view(letter.getView())
            .heart(letter.getHeart())
            .letterStatus(letter.getLetterStatus())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .answerResponseDto(answerResponseDto)
            .totalComments(totalComments)
            .liked(liked)
            .build();
    }

}
