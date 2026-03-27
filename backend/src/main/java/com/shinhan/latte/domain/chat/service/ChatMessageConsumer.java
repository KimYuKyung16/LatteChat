package com.shinhan.latte.domain.chat.service;

import com.shinhan.latte.domain.chat.dto.kafka.ChatAcceptEvent;
import com.shinhan.latte.domain.chat.dto.kafka.ChatMessageEvent;
import com.shinhan.latte.domain.chat.dto.kafka.ChatRequestEvent;
import com.shinhan.latte.domain.chat.dto.response.ChatAcceptNotificationDto;
import com.shinhan.latte.domain.chat.dto.response.ChatMessageDto;
import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.chat.entity.ChatRoom;
import com.shinhan.latte.domain.chat.repository.ChatMessageRepository;
import com.shinhan.latte.domain.chat.repository.ChatRoomRepository;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessageConsumer {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatRoomSessionService chatRoomSessionService;

    // 채팅 메시지 처리
    @KafkaListener(topics = "chat-message-topic")
    public void handleChatMessage(@Payload ChatMessageEvent event, Acknowledgment acknowledgment) {
        try {
            String eventId = event.eventId();
            if (chatMessageRepository.existsById(eventId)) {
                acknowledgment.acknowledge();
                return;
            }
            Long chatRoomId = event.chatRoomId();
            Long senderId = event.seniorId() != null ? event.seniorId() : event.juniorId();
            MemberType senderType = event.memberType();

            ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

            Long receiverId = (senderType == MemberType.JUNIOR)
                ? chatRoom.getSenior().getSeniorId()  // Junior가 보낸 경우 receiver = Senior
                : chatRoom.getJunior().getJuniorId(); // Senior가 보낸 경우 receiver = Junior

            boolean isRead;
            if (senderType == MemberType.SENIOR) {
                // Senior가 보낸 경우
                isRead = chatRoomSessionService.checkUsersInChatRoom(chatRoomId, senderId, receiverId);
            } else {
                // Junior가 보낸 경우
                isRead = chatRoomSessionService.checkUsersInChatRoom(chatRoomId, receiverId, senderId);
            }

            // MongoDB에 메시지 저장
            ChatMessage chatMessage = ChatMessage.builder()
                .chatId(eventId)
                .chatRoomId(chatRoomId)
                .content(event.content())
                .senderId(senderId)
                .senderType(senderType)
                .isRead(isRead)
                .createdAt(event.timestamp())
                .build();

            chatMessageRepository.save(chatMessage);

            // 채팅방 마지막 메시지 시간 업데이트
            updateChatRoomLastMessage(chatRoom.getChatRoomId());

            ChatMessageDto responseDto = null;

            if(senderType == MemberType.SENIOR)
            {
                responseDto = ChatMessageDto.builder()
                    .chatRoomId(chatRoomId)
                    .seniorId(senderId)
                    .memberType(senderType)
                    .content(chatMessage.getContent())
                    .build();
            }
            else if(senderType == MemberType.JUNIOR)
            {
                responseDto = ChatMessageDto.builder()
                    .chatRoomId(chatRoomId)
                    .juniorId(senderId)
                    .memberType(senderType)
                    .content(chatMessage.getContent())
                    .build();
            }

            messagingTemplate.convertAndSend("/sub/chat/room/" + event.chatRoomId(), responseDto);

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("채팅 메시지 처리 실패", e);
            acknowledgment.acknowledge();
        }
    }

    // 채팅 요청 처리
    @KafkaListener(topics = "chat-request-topic")
    public void handleChatRequest(@Payload ChatRequestEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("채팅 요청 이벤트 수신 - SeniorId: {}", event.seniorId());

            // 1. 실시간 전송 (구독 중인 클라이언트가 있으면 수신)
            ChatMessageDto requestMessage = ChatMessageDto.builder()
                .chatRoomId(event.chatRoomId())
                .juniorId(event.juniorId())
                .memberType(MemberType.JUNIOR)
                .build();

            messagingTemplate.convertAndSend("/sub/chat/room/" + event.chatRoomId(), requestMessage);
            log.info("채팅 요청 실시간 전송 완료 - JuniorId: {}", event.juniorId());

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("채팅 요청 처리 실패", e);
            acknowledgment.acknowledge();
        }
    }

    // 채팅 수락 처리
    @KafkaListener(topics = "chat-accept-topic")
    public void handleChatAccept(@Payload ChatAcceptEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("채팅 수락 이벤트 수신 - SeniorId: {}", event.seniorId());

            // 요청자에게 수락 알림 전송
            ChatMessageDto notification = ChatMessageDto.builder()
                .chatRoomId(event.chatRoomId())
                .seniorId(event.seniorId())
                .memberType(MemberType.SENIOR)
                .build();

            messagingTemplate.convertAndSend("/sub/chat/room/" + event.chatRoomId(), notification);

            acknowledgment.acknowledge();
            log.info("채팅 수락 알림 전송 완료 - SeniorId: {}", event.seniorId());

        } catch (Exception e) {
            log.error("채팅 수락 처리 실패", e);
            acknowledgment.acknowledge();
        }
    }

    // 채팅 거절 처리
    @KafkaListener(topics = "chat-reject-topic")
    public void handleChatReject(@Payload ChatAcceptEvent event, Acknowledgment acknowledgment) {
        try {
            // 요청자에게 거절 알림 전송
            ChatMessageDto notification = ChatMessageDto.builder()
                .chatRoomId(event.chatRoomId())
                .seniorId(event.seniorId())
                .memberType(MemberType.SENIOR)
                .build();

            messagingTemplate.convertAndSend("/sub/chat/room/" + event.chatRoomId(), notification);

            acknowledgment.acknowledge();

        } catch (Exception e) {
            acknowledgment.acknowledge();
        }
    }

    private void updateChatRoomLastMessage(Long chatRoomId) {
        try {
            ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId).orElse(null);
            if (chatRoom != null) {
                chatRoom.updateLastMessageTime();
                chatRoomRepository.save(chatRoom);
            }
        } catch (Exception e) {
            log.error("채팅방 마지막 메시지 시간 업데이트 실패", e);
        }
    }
}
