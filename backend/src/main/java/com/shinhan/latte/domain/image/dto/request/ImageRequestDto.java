package com.shinhan.latte.domain.image.dto.request;

import jakarta.validation.constraints.NotBlank;

// 프론트에서 오는 요청 데이터
public record ImageRequestDto(
    @NotBlank String prompt,
    String size // 1024x1024 또는 1024x1792 또는 1792x1024
) {

}
