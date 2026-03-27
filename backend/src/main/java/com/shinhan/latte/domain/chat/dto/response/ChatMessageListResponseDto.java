package com.shinhan.latte.domain.chat.dto.response;

import java.util.List;

public record ChatMessageListResponseDto(
    List<ChatMessageResponseDto> chatMessageList
) {

}
