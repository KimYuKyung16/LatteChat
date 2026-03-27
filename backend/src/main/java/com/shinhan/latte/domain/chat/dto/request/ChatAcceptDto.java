package com.shinhan.latte.domain.chat.dto.request;

public record ChatAcceptDto (
    Long chatRoomId,
    Long seniorId,
    Long juniorId
) {

}
