package com.shinhan.latte.domain.chat.dto.kafka;

// Kafka 이벤트 - 채팅 메시지

import com.shinhan.latte.domain.chat.dto.response.ChatMessageDto;
import com.shinhan.latte.domain.member.entity.MemberType;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ChatMessageEvent (
    String eventId,
    Long chatRoomId,
    Long juniorId,
    Long seniorId,
    MemberType memberType,
    String content,
    LocalDateTime timestamp,
    String eventType // MESSAGE, REQUEST, ACCEPT
) {

//    public static ChatMessageEvent fromDto(ChatMessageDto dto) {
//        return ChatMessageEvent.builder()
//            .eventId(UUID.randomUUID().toString())
//            .chatRoomId(dto.chatRoomId())
//            .seniorId(dto.seniorId())
//            .juniorId(dto.juniorId())
//            .memberType(dto.memberType())
//            .content(dto.content())
//            .timestamp(LocalDateTime.now())
//            .eventType("MESSAGE")
//            .build();
//    }
}
