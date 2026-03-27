package com.shinhan.latte.global.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.ObjectUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider;
    private static final String BEARER = "Bearer ";
    private static final String HEADER = "Authorization";


    /**
     * JWT 인증 필터
     * HTTP 요청을 가로채 JWT 토큰을 검사하고, 유효한 경우 인증 정보를 설정
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        try {
            String path = request.getRequestURI();

            // 요청 헤더의 Authorization 키 값 조회
            String authorizationHeader = request.getHeader(HEADER);
            // Bearer 접두사를 제거하여 토큰 추출
            String token = getAccessToken(authorizationHeader);
            // 토큰이 유효한 경우, 인증 정보를 설정(SecurityContext에 인증정보 저장)
            if (!ObjectUtils.isEmpty(token) && tokenProvider.isValidToken(token)) {
                Authentication authentication = tokenProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);

        } catch (IllegalAccessError e)
        {
            return; // 예외 발생 시 종료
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
