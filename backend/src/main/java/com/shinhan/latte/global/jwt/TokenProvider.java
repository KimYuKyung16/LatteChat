package com.shinhan.latte.global.jwt;

import com.shinhan.latte.domain.member.entity.Member;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.time.Duration;
import java.util.Collections;
import java.util.Date;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenProvider {

    @Value("${jwt.secret.key}")
    private String secretKeyString;
    private RedisTemplate<String, String> redisTemplate;

    private Key secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    // 토큰 만료시간 설정
    private static final long ACCESS_TOKEN_EXPIRE_TIME =
        1000 * 60 * 60 * 25 * 14L; // 2주
    private static final long REFRESH_TOKEN_EXPIRE_TIME =
        1000 * 60 * 60 * 25 * 14L; // 2주

    // 토큰에 포함할 기본 정보와 클레임 키값 설정
    private static final String AUTH_CLAIM = "auth";

    /**
     * AccessToken 생성 메소드 사용자 이메일 정보를 포함해 AccessToken 생성
     */
    public String createAccessToken(Member member) {
        Date now = new Date();
        // 액세스토큰 발급
        return Jwts.builder()
            // 헤더 - 토큰 타입: JWT
            .setHeaderParam(Header.TYPE, Header.JWT_TYPE)
            // 내용 - 토큰이 발급된 시간: 현재 시간
            .setIssuedAt(now)
            // 내용 - 토큰 만료 시간: expiredMs 변수값
            .setExpiration(new Date(now.getTime() + ACCESS_TOKEN_EXPIRE_TIME))
            // 내용 - 토큰 제목: 사용자 이메일
            .setSubject(member.getEmail())
            // 서명 - 시크릿키와 함께 해시값을 HS256 방식으로 암호화
            .signWith(SignatureAlgorithm.HS256, secretKey)
            .compact();
    }

    // email 클레임 값 추출
    public String extractEmail(String accessToken) {
        if (isValidToken(accessToken)) {
            return getClaims(accessToken).getSubject();
        }
        return null;
    }

    // 유효한 토큰인지 검증
    public boolean isValidToken(String token) {
        try {
            // secretKey를 사용해 토큰 복호화
            Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token); // 디코딩하고 검증 확인
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            // Token이 잘못된 경우
            throw new IllegalArgumentException("토큰 잘못됨");
        } catch (ExpiredJwtException e) {
            // 토큰이 만료된 경우
            throw new IllegalArgumentException("만료된 토큰");
        } catch (UnsupportedJwtException e) {
            // 지원하지 않는 토큰 형식인 경우
            throw new IllegalArgumentException("지원하지 않는 토큰");
        } catch (IllegalArgumentException e) {
            // JWT 클레임 문자열이 비어있는 경우
            throw new IllegalArgumentException("문자열 비어있음");
        }
    }

    // JWT 토큰의 클레임에서 사용자 이메일과 권한 정보를 추출하여 Authentication 객체 생성
    public Authentication getAuthentication(String token) {
        // 토큰 복호화
        Claims claims = getClaims(token);

        // 토큰에서 정보를 꺼냄
        Set<SimpleGrantedAuthority> authorities = Collections
            .singleton(new SimpleGrantedAuthority("ROLE_USER"));

        return new UsernamePasswordAuthenticationToken(new org.springframework.security.core.userdetails
            .User(claims.getSubject(), "", authorities), token, authorities);
    }

    // 토큰 복호화 후 페이로드 반환
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

}
