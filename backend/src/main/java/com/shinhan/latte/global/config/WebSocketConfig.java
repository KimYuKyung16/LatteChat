package com.shinhan.latte.global.config;

import com.shinhan.latte.global.handler.StompHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// STOMP 사용 할 때 WebSocketMessageBrokerConfigurer 확장 해서 사용
// STOMP 안 쓸 때는 WebSocketConfigurer
@Configuration
@Slf4j
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final StompHandler stompHandler;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // server -> client 주소
        registry.enableSimpleBroker("/sub");

        // client -> server 주소
        registry.setApplicationDestinationPrefixes("/pub");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/connection") // client가 최초로 WebSocket 연결 맺는 엔트포인트
            .setAllowedOriginPatterns("*")
            .withSockJS();
        registry.addEndpoint("/connection")
            .setAllowedOriginPatterns("*");
    }

    // JWT 인증 관련
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompHandler);
    }
}