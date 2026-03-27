package com.shinhan.latte.global.handler;

import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import com.shinhan.latte.global.jwt.TokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StompHandler implements ChannelInterceptor {

    private final TokenProvider tokenProvider;

    // presend: 웹소켓 연결 시 JWT 토큰 검증(/connection)
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        // websocket 연결, 채팅 메시지 전송 시 토큰 검증
        if (accessor.getCommand() == StompCommand.CONNECT
            || accessor.getCommand() == StompCommand.SEND) {
            String accessToken = accessor.getFirstNativeHeader("Authorization");

            if (accessToken == null || !accessToken.startsWith("Bearer ")) {
                throw new CustomException(ErrorCode.ACCESS_DENIED);
            }
            accessToken = accessToken.substring(7);
            try {
                tokenProvider.isValidToken(accessToken);
            } catch (Exception e) {
                throw new CustomException(ErrorCode.INVALID_TOKEN);
            }
        }
        return message;
    }
}
