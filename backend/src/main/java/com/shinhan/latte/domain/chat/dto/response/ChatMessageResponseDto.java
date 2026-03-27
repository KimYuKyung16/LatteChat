package com.shinhan.latte.domain.chat.dto.response;

import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.member.entity.MemberType;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record ChatMessageResponseDto(
    String chatId,
    Long chatRoomId,
    String content,
    Long senderId,
    MemberType senderType,
    boolean isRead,
    LocalDateTime createdAt
){

    public static ChatMessageResponseDto from(ChatMessage chatMessage){
        return ChatMessageResponseDto.builder()
            .chatId(chatMessage.getChatId())
            .chatRoomId(chatMessage.getChatRoomId())
            .senderId(chatMessage.getSenderId())
            .senderType(chatMessage.getSenderType())
            .content(chatMessage.getContent())
            .isRead(chatMessage.isRead())
            .createdAt(chatMessage.getCreatedAt())
            .build();
    }
}