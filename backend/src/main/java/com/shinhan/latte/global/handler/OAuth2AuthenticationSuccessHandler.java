package com.shinhan.latte.global.handler;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.member.repository.MemberRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import com.shinhan.latte.global.jwt.TokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final TokenProvider tokenProvider;
    private final MemberRepository memberRepository;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException
    {
        // OAuth2 인증된 사용자 정보 가져오기
        DefaultOAuth2User oAuth2User = (DefaultOAuth2User) authentication.getPrincipal();
        // 사용자 속성에서 이메일 추출
        String email = (String) oAuth2User.getAttributes().get("email");
        // email을 통해 데이터베이스에서 Member 조회
        Member member = memberRepository.findByEmail(email)
            .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));


        // AccessToken, RefreshToken 발급
        String accessToken = tokenProvider.createAccessToken(member);
//        String refreshToken = tokenProvider.createRefreshToken(member);
        // 리프레시 토큰 저장
//        tokenProvider.saveRefreshToken(member.getMemberId(), refreshToken);
        // 추가한 부분 - 유경
        ResponseCookie cookie = ResponseCookie.from("accessToken", accessToken)
            .httpOnly(true)
            .secure(true)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofHours(24)) // 만료시간
            .build();

        response.addHeader("Set-Cookie", cookie.toString());

        if(member.getMemberType() == null)
        {
            // 새로운 유저일때
            response.sendRedirect("http://43.201.105.166:3000/oauth/callback?token=" + accessToken + "&status=new" + "&memberId=" + member.getMemberId());
        }
        else if(member.getMemberType() == MemberType.JUNIOR)
        {
            // 주니어일때
            Junior junior = juniorRepository.findOptionalByMember(member)
                    .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            response.sendRedirect("http://43.201.105.166:3000/oauth/callback?token=" + accessToken + "&status=exist" + "&juniorId=" + junior.getJuniorId());
        }
        else if(member.getMemberType() == MemberType.SENIOR)
        {
            // 시니어일때
            Senior senior = seniorRepository.findOptionalByMember(member)
                .orElseThrow(()->new CustomException(ErrorCode.SENIOR_NOT_FOUND));
            response.sendRedirect("http://43.201.105.166:3000/oauth/callback?token=" + accessToken + "&status=exist" + "&seniorId=" + senior.getSeniorId());
        }
//        // 응답 데이터 반환
//        response.sendRedirect("http://localhost:3000/oauth/callback?token=" + accessToken);

    }

}
