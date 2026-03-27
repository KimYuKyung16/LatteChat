package com.shinhan.latte.domain.member.service;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.dto.response.MemberResponseDto;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.member.repository.MemberRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import com.shinhan.latte.global.jwt.TokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final TokenProvider tokenProvider;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;

    // 토큰으로 회원 정보 조회
    public MemberResponseDto getMemberInfoByToken(String token) {

        // 토큰에서 email 추출
        String email = tokenProvider.extractEmail(token);

        // DB에서 회원 정보 조회
        Member member = memberRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("존재하지 않는 회원입니다."));

        MemberResponseDto memberResponseDto = null;
        if(member.getMemberType() == MemberType.JUNIOR)
        {
            Junior junior = juniorRepository.findOptionalByMember(member)
                .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            memberResponseDto = MemberResponseDto.builder()
                .memberType(member.getMemberType())
                .juniorId(junior.getJuniorId())
                .build();
        }
        else if(member.getMemberType() == MemberType.SENIOR)
        {
            Senior senior = seniorRepository.findOptionalByMember(member)
                .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            memberResponseDto = MemberResponseDto.builder()
                .memberType(member.getMemberType())
                .seniorId(senior.getSeniorId())
                .build();
        }

        return memberResponseDto;
    }

}
