package com.shinhan.latte.domain.chat.dto.response;

import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.member.entity.MemberType;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record ChatMessageDto(
    Long chatRoomId,
    Long juniorId,
    Long seniorId,
    MemberType memberType,
    String content
) {}