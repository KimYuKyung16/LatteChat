package com.shinhan.latte.domain.member.controller;


import com.shinhan.latte.domain.member.dto.request.LoginRequestDto;
import com.shinhan.latte.domain.member.dto.request.SignupRequestDto;
import com.shinhan.latte.domain.member.service.AuthService;
import com.shinhan.latte.global.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Tag(name = "Auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "회원 가입")
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequestDto requestDto)
    {
        authService.createUser(requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "이메일 로그인")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto requestDto)
    {
        return ResponseEntity.status(HttpStatus.OK).body(authService.login(requestDto));

    }

}
