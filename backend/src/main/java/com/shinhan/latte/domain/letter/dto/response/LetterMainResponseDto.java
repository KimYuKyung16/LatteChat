package com.shinhan.latte.domain.letter.dto.response;

import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record LetterMainResponseDto(
    Long letterId,
    Long juniorId,
    String juniorName,
    String title,
    String content,
    String image,
    Keyword category,
    int view,
    int heart,
    boolean liked,
    long countComments,
    LocalDateTime createAt
) {
    // entity -> dto 변환
    public static LetterMainResponseDto from(Letter letter, long countComments)
    {
        return LetterMainResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(letter.getJunior() != null ? letter.getJunior().getJuniorId() : null)
            .juniorName(letter.getJunior() != null ? letter.getJunior().getName() : null)
            .title(letter.getTitle())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .countComments(countComments)
            .createAt(letter.getCreatedAt())
            .build();
    }

    public static LetterMainResponseDto from(Letter letter, boolean liked, long countComments)
    {
        return LetterMainResponseDto.builder()
            .letterId(letter.getLetterId())
            .juniorId(letter.getJunior() != null ? letter.getJunior().getJuniorId() : null)
            .juniorName(letter.getJunior() != null ? letter.getJunior().getName() : null)
            .title(letter.getTitle())
            .view(letter.getView())
            .heart(letter.getHeart())
            .content(letter.getContent())
            .image(letter.getImage())
            .category(letter.getCategory().getCategory())
            .countComments(countComments)
            .liked(liked)
            .createAt(letter.getCreatedAt())
            .build();
    }
}
