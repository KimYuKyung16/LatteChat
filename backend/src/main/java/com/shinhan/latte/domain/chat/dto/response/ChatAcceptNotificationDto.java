package com.shinhan.latte.domain.chat.dto.response;

public record ChatAcceptNotificationDto(
    Long chatRoomId,
    Long receiverId,
    String content
) {

}
