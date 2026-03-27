package com.shinhan.latte.domain.chat.contoller;

import com.shinhan.latte.domain.chat.dto.request.ChatAcceptDto;
import com.shinhan.latte.domain.chat.dto.request.ChatRequestDto;
import com.shinhan.latte.domain.chat.dto.response.ChatAcceptNotificationDto;
import com.shinhan.latte.domain.chat.dto.response.ChatMessageDto;
import com.shinhan.latte.domain.chat.dto.response.ChatRoomSummaryDto;
import com.shinhan.latte.domain.chat.service.ChatMessageService;
import com.shinhan.latte.domain.chat.service.ChatRoomService;
import com.shinhan.latte.domain.member.entity.MemberType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Controller
@Tag(name = "Chat")
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageController {

    private final SimpMessageSendingOperations messageSendingOperations;
    private final ChatMessageService chatMessageService;
    private final ChatRoomService chatRoomService;

    @Operation(summary = "채팅 요청", description = "상대방에게 채팅 요청을 보냅니다.")
    @MessageMapping("/request")
    public void requestChat(ChatRequestDto requestDto) {
        chatMessageService.requireChat(requestDto);
    }

    @Operation(summary = "채팅 수락", description = "채팅 요청을 수락합니다.")
    @MessageMapping("/accept")
    public void acceptChat(ChatAcceptDto acceptDto) {
        // 채팅방 상태를 활성화
        chatMessageService.acceptChatRoom(acceptDto);
    }

    @Operation(summary = "채팅 거절")
    @PatchMapping("/{chatRoomId}/reject")
    public void rejectChat(ChatAcceptDto acceptDto)
    {
        chatMessageService.rejectChat(acceptDto);
    }

    @Operation(summary = "채팅 생성", description = "채팅 메세지 생성")
    @MessageMapping("/message")
    public void message(ChatMessageDto messageDto)
    {
        chatMessageService.saveMessage(messageDto);
    }

    @Operation(summary = "채팅 메시지 목록 조회", description = "해당 채팅방의 메시지 목록을 조회")
    @GetMapping("/{chatRoomId}")
    public ResponseEntity<?> getMessageList(@PathVariable("chatRoomId") Long chatRoomId) {
        return ResponseEntity.ok(chatMessageService.getMessageList(chatRoomId));
    }

    @Operation(summary = "채팅 리스트 조회")
    @GetMapping("/{userId}/rooms")
    public ResponseEntity<?> getChatRooms(@PathVariable Long userId, @RequestParam MemberType memberType) {
        return ResponseEntity.ok(chatRoomService.getChatRoomsWithUnreadCount(userId, memberType));
    }

    @Operation(summary = "채팅방 입장", description = "채팅방에 들어가면 안읽은 메시지를 읽음 처리")
    @PostMapping("/{chatRoomId}/enter")
    public ResponseEntity<?> enterChatRoom(@PathVariable Long chatRoomId,
        @RequestParam MemberType memberType) {
        chatMessageService.markMessagesAsRead(chatRoomId, memberType);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "채팅방 퇴장", description = "채팅방에서 나가면 상태 제거")
    @PostMapping("/{chatRoomId}/leave")
    public ResponseEntity<?> leaveChatRoom(@PathVariable Long chatRoomId,
        @RequestParam MemberType memberType) {
        chatMessageService.leaveChatRoom(chatRoomId, memberType);
        return ResponseEntity.ok().build();
    }

}
