package com.shinhan.latte.domain.chat.service;

import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import com.shinhan.latte.domain.seniorLetter.repository.SeniorLetterRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import com.shinhan.latte.domain.chat.dto.kafka.ChatAcceptEvent;
import com.shinhan.latte.domain.chat.dto.kafka.ChatMessageEvent;
import com.shinhan.latte.domain.chat.dto.kafka.ChatRequestEvent;
import com.shinhan.latte.domain.chat.dto.request.ChatAcceptDto;
import com.shinhan.latte.domain.chat.dto.request.ChatRequestDto;
import com.shinhan.latte.domain.chat.dto.response.ChatMessageDto;
import com.shinhan.latte.domain.chat.dto.response.ChatMessageListResponseDto;
import com.shinhan.latte.domain.chat.dto.response.ChatMessageResponseDto;
import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.chat.entity.ChatRoom;
import com.shinhan.latte.domain.chat.entity.ChatRoomCondition;
import com.shinhan.latte.domain.chat.repository.ChatMessageRepository;
import com.shinhan.latte.domain.chat.repository.ChatRoomRepository;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional
@RequiredArgsConstructor
@Service
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessageSendingOperations messageSendingOperations;
    private final ChatRoomRepository chatRoomRepository;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;
    private final SeniorLetterRepository seniorLetterRepository;
    private final LetterRepository letterRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ChatRoomSessionService chatRoomSessionService;
    private final MongoTemplate mongoTemplate;

    private static final String CHAT_MESSAGE_TOPIC = "chat-message-topic";
    private static final String CHAT_REQUEST_TOPIC = "chat-request-topic";
    private static final String CHAT_ACCEPT_TOPIC = "chat-accept-topic";
    private static final String CHAT_REJECT_TOPIC = "chat-reject-topic";

    // 채팅 메세지 저장
    public void saveMessage(ChatMessageDto messageDto) {
        try {
            // 채팅방 존재 여부 확인
            chatRoomRepository.findById(messageDto.chatRoomId())
                .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

            // Kafka로 메시지 이벤트 발행
            String messageId = UUID.randomUUID().toString();

            ChatMessageEvent event = ChatMessageEvent.builder()
                .eventId(messageId)
                .chatRoomId(messageDto.chatRoomId())
                .juniorId(messageDto.juniorId())
                .seniorId(messageDto.seniorId())
                .memberType(messageDto.memberType())
                .content(messageDto.content())
                .timestamp(LocalDateTime.now())
                .eventType("MESSAGE")
                .build();
            kafkaTemplate.send(CHAT_MESSAGE_TOPIC, messageDto.chatRoomId().toString(), event);

        } catch (Exception e) {
            throw e;
        }
    }

    // 채팅 목록 불러오기
    @Transactional(readOnly = true)
    public List<ChatMessageResponseDto> getMessageList(Long chatRoomId) {
        chatRoomRepository.findById(chatRoomId)
            .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

        // 해당 채팅방의 메시지 찾기 (생성된 순으로)
        List<ChatMessage> messages = chatMessageRepository.findAllByChatRoomIdOrderByCreatedAtAsc(chatRoomId);

        return messages.stream()
            .collect(Collectors.toMap(
                ChatMessage::getChatId,  // 키: chatId
                Function.identity(),     // 값: ChatMessage 객체
                (existing, replacement) -> existing,  // 중복 시 기존 값 유지
                LinkedHashMap::new    // 순서 유지
            ))
            .values()
            .stream()
            .map(ChatMessageResponseDto::from)
            .collect(Collectors.toList());
    }

    // 채팅 수락
    public void acceptChatRoom(ChatAcceptDto acceptDto) {
        try {
            ChatRoom chatRoom = chatRoomRepository.findById(acceptDto.chatRoomId())
                .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

            // 채팅방 상태 업데이트
            chatRoom.accept();
            chatRoomRepository.save(chatRoom);

            // 사연 상태 업데이트
            Junior junior = juniorRepository.findById(acceptDto.juniorId())
                .orElseThrow(()-> new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            Senior senior = seniorRepository.findById(acceptDto.seniorId())
                .orElseThrow(()-> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
            SeniorLetter seniorLetter = seniorLetterRepository
                .findBySeniorAndLetterJunior(
                    senior,
                    junior
                )
                .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

            // Letter 상태 변경
            Letter letter = seniorLetter.getLetter();
            letter.updateStatus(LetterStatus.MATCHED);
            letterRepository.save(letter);

            // Kafka로 수락 이벤트 발행
            ChatAcceptEvent event = ChatAcceptEvent.from(acceptDto, chatRoom.getChatRoomId());

            kafkaTemplate.send(CHAT_ACCEPT_TOPIC, acceptDto.seniorId().toString(), event);

            log.info("채팅 수락 이벤트 발행 - ChatRoomId: {}", acceptDto.chatRoomId());
        } catch (Exception e) {
            log.error("채팅 수락 처리 실패", e);
            throw e;
        }
    }

    // 채팅 요청
    public void requireChat(ChatRequestDto requestDto) {
        try {
            Junior junior = juniorRepository.findById(requestDto.juniorId())
                .orElseThrow(() -> new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            Senior senior = seniorRepository.findById(requestDto.seniorId())
                .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
            ChatRoom chatRoom = chatRoomRepository.findBySeniorAndJunior(senior, junior)
                .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

            // Kafka로 요청 이벤트 발행
            ChatRequestEvent event = ChatRequestEvent.from(requestDto, chatRoom.getChatRoomId());
            kafkaTemplate.send(CHAT_REQUEST_TOPIC, requestDto.juniorId().toString(), event);

            log.info("채팅 요청 이벤트 발행 - SeniorId: {}, JuniorId: {}",
                requestDto.seniorId(), requestDto.juniorId());

        } catch (Exception e) {
            log.error("채팅 요청 처리 실패", e);
            throw e;
        }
    }

    // 채팅 거절
    @Transactional
    public void rejectChat(ChatAcceptDto dto) {
        ChatRoom chatRoom = chatRoomRepository.findById(dto.chatRoomId())
            .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));
        chatRoom.reject();
        chatRoomRepository.save(chatRoom);

        ChatAcceptEvent event = ChatAcceptEvent.from(dto, chatRoom.getChatRoomId());
        kafkaTemplate.send(CHAT_REJECT_TOPIC, dto.seniorId().toString(), event);
    }

    // 채팅방 입장 시 읽음 처리
    @Transactional
    public void markMessagesAsRead(Long chatRoomId, MemberType memberType) {

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
            .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

        // memberType 기준 상대방 senderType
        MemberType oppositeType = (memberType == MemberType.SENIOR) ? MemberType.JUNIOR : MemberType.SENIOR;

        List<ChatMessage> unreadMessages = chatMessageRepository
            .findByChatRoomIdAndSenderTypeAndIsReadFalse(chatRoomId, oppositeType);

//        if (!unreadMessages.isEmpty()) {
//            unreadMessages.forEach(ChatMessage::markAsRead);
//            chatMessageRepository.saveAll(unreadMessages);
//        }

        // MongoTemplate 사용하여 DB에 바로 반영
        Query query = new Query(Criteria.where("chatRoomId").is(chatRoomId)
            .and("senderType").is(oppositeType)
            .and("isRead").is(false));
        Update update = new Update()
            .set("isRead", true)
            .currentDate("readAt");

        mongoTemplate.updateMulti(query, update, ChatMessage.class);

        // Redis에 입장 상태 저장
        Long userId = (memberType == MemberType.SENIOR)
            ? chatRoom.getSenior().getSeniorId()
            : chatRoom.getJunior().getJuniorId();

        chatRoomSessionService.enterChatRoom(chatRoomId, userId, memberType);

    }
    @Transactional
    public void leaveChatRoom(Long chatRoomId, MemberType memberType) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
            .orElseThrow(() -> new CustomException(ErrorCode.CHATROOM_NOT_FOUND));

        Long userId = (memberType == MemberType.SENIOR)
            ? chatRoom.getSenior().getSeniorId()
            : chatRoom.getJunior().getJuniorId();

        chatRoomSessionService.leaveChatRoom(chatRoomId, userId, memberType);
    }
}
