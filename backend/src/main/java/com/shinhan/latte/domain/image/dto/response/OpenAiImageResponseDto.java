package com.shinhan.latte.domain.image.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// 오픈ai 응답 구조
public record OpenAiImageResponseDto(
    long created,
    List<DataItem> data
) {
    public record DataItem(
        @JsonProperty("b64_json") String b64_json,
        String url
    ) {}
}
