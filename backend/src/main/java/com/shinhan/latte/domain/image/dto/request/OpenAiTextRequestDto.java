package com.shinhan.latte.domain.image.dto.request;

public record OpenAiTextRequestDto(
    String model,
    String input

) {
    public static OpenAiTextRequestDto of(String model, String input) {
        return new OpenAiTextRequestDto(model, input);
    }
}
