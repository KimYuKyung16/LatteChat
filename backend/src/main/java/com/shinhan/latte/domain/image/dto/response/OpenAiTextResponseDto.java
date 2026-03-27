package com.shinhan.latte.domain.image.dto.response;

import java.util.List;

public record OpenAiTextResponseDto(
    List<Output> output
) {
    public record Output(
        List<Content> content
    ) {
        public record Content(
            String type,
            String text
        ) {}
    }
    // 편의 메서드: 첫 번째 메시지의 텍스트만 바로 가져오기
    public String firstMessageText() {
        if (output != null && !output.isEmpty()) {
            Output firstOutput = output.get(0);
            if (firstOutput.content() != null && !firstOutput.content().isEmpty()) {
                return firstOutput.content().get(0).text();
            }
        }
        return null;
    }
}
