package com.shinhan.latte.domain.chat.dto.kafka;

import com.shinhan.latte.domain.chat.dto.request.ChatAcceptDto;
import com.shinhan.latte.domain.chat.dto.request.ChatRequestDto;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ChatAcceptEvent(
    String eventId,
    Long chatRoomId,
    Long seniorId,
    Long juniorId,
    LocalDateTime timestamp
) {
    public static ChatAcceptEvent from(ChatAcceptDto dto, Long chatRoomId) {
        return ChatAcceptEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .chatRoomId(chatRoomId)
            .seniorId(dto.seniorId())
            .juniorId(dto.juniorId())
            .timestamp(LocalDateTime.now())
            .build();
    }
}
