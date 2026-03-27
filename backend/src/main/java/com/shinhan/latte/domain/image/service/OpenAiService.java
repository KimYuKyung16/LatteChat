package com.shinhan.latte.domain.image.service;


import com.shinhan.latte.domain.image.dto.request.OpenAiImageRequestDto;
import com.shinhan.latte.domain.image.dto.request.OpenAiTextRequestDto;
import com.shinhan.latte.domain.image.dto.response.OpenAiImageResponseDto;
import com.shinhan.latte.domain.image.dto.response.OpenAiTextResponseDto;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OpenAiService {

    WebClient webClient = WebClient.builder().build();

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.base-url}")
    private String baseUrl;

    @Value("${openai.model}")
    private String model;

    public OpenAiTextResponseDto summarizePrompt(String prompt) {
        String summaryPrompt = """
            다음 프롬프트를 DALL·E 이미지 생성에 최적화되도록 100자 이내로 요약하세요.
            불필요한 문장은 제거하고 핵심 시각 요소와 스타일만 남겨주세요.
            귀여운 사람이 등장하고, 그 사람의 현재 상황이 잘 드러나도록 4컷 만화로 생성해주세요.
            이미지는 디즈니풍으로 만들어주세요.
            
            원본:
            %s
            """.formatted(prompt);

        OpenAiTextRequestDto body = OpenAiTextRequestDto.of("gpt-4o-mini", summaryPrompt);

        return webClient.post()
            .uri(baseUrl + "/responses")
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + apiKey)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(OpenAiTextResponseDto.class)
            .block();
    }

}
