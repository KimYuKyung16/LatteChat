package com.shinhan.latte.domain.member.controller;

import com.shinhan.latte.domain.member.dto.request.JuniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.dto.request.SeniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.dto.response.MemberResponseDto;
import com.shinhan.latte.domain.member.service.MemberOnboardingService;
import com.shinhan.latte.domain.member.service.MemberService;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;
    private static final String BEARER = "Bearer ";
    private static final String HEADER = "Authorization";

    @Operation(summary = "현재 로그인한 회원 정보 조회")
    @GetMapping("/me")
    public MemberResponseDto getMemberInfo(HttpServletRequest request) {
        try {
            // 요청 헤더의 Authorization 키 값 조회
            String authorizationHeader = request.getHeader(HEADER);
            // Bearer 접두사를 제거하여 토큰 추출
            String token = getAccessToken(authorizationHeader);

            return memberService.getMemberInfoByToken(token);

        } catch (RuntimeException e) {
            throw new CustomException(ErrorCode.MEMBER_NOT_FOUND);
        }
    }
    /**
     * Authorization 헤더에서 Bearer 접두사를 제거해 토큰 추출
     */
    private String getAccessToken(String authorizationHeader){

        if(authorizationHeader != null && authorizationHeader.startsWith(BEARER)){
            return authorizationHeader.substring(BEARER.length());
        }
        return null;
    }
}
