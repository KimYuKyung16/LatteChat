package com.shinhan.latte.domain.image.service;

import com.shinhan.latte.domain.image.dto.request.OpenAiImageRequestDto;
import com.shinhan.latte.domain.image.dto.response.OpenAiImageResponseDto;
import com.shinhan.latte.domain.image.dto.response.OpenAiTextResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageService {

    private final OpenAiService openAiService;
    ExchangeStrategies strategies = ExchangeStrategies.builder()
        .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024)) // 16MB로 증가
        .build();

    WebClient webClient = WebClient.builder()
        .exchangeStrategies(strategies)
        .build();

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.base-url}")
    private String baseUrl;

    @Value("${openai.model}")
    private String model;

    public OpenAiImageResponseDto generate(String prompt, String size) {
        // 프롬포트 요약
        OpenAiTextResponseDto shortPromptDto = openAiService.summarizePrompt(prompt);
        log.info(shortPromptDto.firstMessageText());

        OpenAiImageRequestDto body = OpenAiImageRequestDto.of(shortPromptDto.firstMessageText(), model, size,1);

        return webClient.post()
            .uri(baseUrl + "/images/generations")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + apiKey)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(OpenAiImageResponseDto.class)
            .block();
    }
}
