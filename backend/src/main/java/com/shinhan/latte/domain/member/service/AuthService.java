package com.shinhan.latte.domain.member.service;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.dto.request.LoginRequestDto;
import com.shinhan.latte.domain.member.dto.request.SignupRequestDto;
import com.shinhan.latte.domain.member.dto.response.LoginResponseDto;
import com.shinhan.latte.domain.member.dto.response.MemberResponseDto;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.member.repository.MemberRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import com.shinhan.latte.global.jwt.TokenProvider;
import java.util.Collections;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;

    public void createUser(SignupRequestDto requestDto) {

        if(!requestDto.getPassword().equals(requestDto.getConfirmPassword()))
        {
            throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
        }

        //이메일 중복 확인
        Boolean isExist = memberRepository.existsByEmail(requestDto.getEmail());
        if(isExist)
        {
            throw new CustomException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }
        //멤버에 기본정보 저장
        Member member = Member.builder()
            .email(requestDto.getEmail())
            .age(requestDto.getAge())
            .password(passwordEncoder.encode(requestDto.getPassword())) //비밀번호 암호화
            .build();

        memberRepository.save(member);
    }

    public LoginResponseDto login(LoginRequestDto requestDto) {

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(requestDto.getEmail(), requestDto.getPassword(), Collections.emptyList());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        Member member = memberRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        String accessToken = tokenProvider.createAccessToken(member);
        return LoginResponseDto.from(accessToken);
    }
}
