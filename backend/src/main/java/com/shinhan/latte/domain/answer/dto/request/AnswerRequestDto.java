package com.shinhan.latte.domain.answer.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record AnswerRequestDto(

    @NotBlank(message = "답변을 입력해주세요.")
    String content

) {

}
