package com.shinhan.latte.global.utils;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

    private String message;
    private boolean success;

    public static ApiResponse success(String message) {
        return ApiResponse.builder()
            .message(message)
            .success(true)
            .build();
    }

    // 실패 응답을 위한 정적 팩토리 메서드
    public static ApiResponse failure(String message) {
        return ApiResponse.builder()
            .message(message)
            .success(false)
            .build();
    }

    // 기본 성공 응답
    public static ApiResponse success() {
        return ApiResponse.builder()
            .message("Success")
            .success(true)
            .build();
    }
}
