package com.shinhan.latte.domain.chat.dto.response;

import com.shinhan.latte.domain.chat.entity.ChatRoomCondition;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record ChatRoomSummaryDto(
    JuniorDetailDto juniorDetailDto,
    SeniorDetailDto seniorDetailDto,
    Long chatRoomId,
    Long seniorId,
    Long juniorId,
    long unreadCount,
    ChatRoomCondition chatRoomCondition,
    String lastMessage,
    LocalDateTime lastMessageAt
) {}
