package com.shinhan.latte.domain.image.dto.request;

// openAI Image API에 보낼 요청 구조
public record OpenAiImageRequestDto(
    String prompt,
    String model,
    String size,
    String response_format,  // 추가
    int n
) {
    public static OpenAiImageRequestDto of(String prompt, String model, String size, int n) {
        return new OpenAiImageRequestDto(prompt, model, size, "b64_json", n);
    }
}
