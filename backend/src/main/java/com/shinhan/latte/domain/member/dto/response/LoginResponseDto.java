package com.shinhan.latte.domain.member.dto.response;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.shinhan.latte.domain.member.entity.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String refreshToken;
    private String accessToken;

    public static LoginResponseDto from(String accessToken) {
        return LoginResponseDto.builder()
            .accessToken(accessToken)
            .build();
    }
}
