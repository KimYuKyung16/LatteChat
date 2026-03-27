package com.shinhan.latte.domain.letter.dto.request;

import com.shinhan.latte.domain.category.dto.CategoryDto;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record LetterRequestDto(

    @NotNull(message = "카테고리는 필수 선택입니다.")
    Keyword category,

    @NotBlank(message = "제목은 필수 입력입니다.")
    @Size(max = 100, message = "제목은 최대 100자까지 가능합니다.")
    String title,

    @NotBlank(message = "내용은 필수 입력입니다.")
    @Size(max = 1000, message = "내용은 최대 1000자까지 가능합니다.")
    String content,

    @NotNull(message = "답변 유형을 선택해주세요.")
    @Size(min = 1, message = "하나 이상 선택해주세요.")
    List<@NotBlank(message = "빈 문자열은 허용되지 않습니다.") String> answerType,

    @NotNull(message = "공개 여부를 선택해주세요.")
    Boolean isOpen
) {

}
