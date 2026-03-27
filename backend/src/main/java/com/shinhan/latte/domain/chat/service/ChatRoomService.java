package com.shinhan.latte.domain.chat.service;

import com.shinhan.latte.domain.chat.dto.response.ChatRoomSummaryDto;
import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.chat.entity.ChatRoom;
import com.shinhan.latte.domain.chat.entity.ChatRoomCondition;
import com.shinhan.latte.domain.chat.repository.ChatMessageRepository;
import com.shinhan.latte.domain.chat.repository.ChatRoomRepository;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;

    // 채팅룸 생성
    public void createChatRoom(Senior senior, Junior junior) {

        ChatRoom chatRoom = chatRoomRepository.findBySeniorAndJunior(senior, junior)
            .orElseGet(() -> {
                ChatRoom newChatRoom = ChatRoom.builder()
                    .senior(senior)
                    .junior(junior)
                    .build();
                return chatRoomRepository.save(newChatRoom);
            });

        chatRoomRepository.save(chatRoom);
    }

    // 채팅 목록 조회
    public List<ChatRoomSummaryDto> getChatRoomsWithUnreadCount(Long userId, MemberType memberType) {

        // senior 채팅방 마지막 메시지 기준으로 가져옴
        List<ChatRoom> chatRooms = null;

        if (memberType == MemberType.JUNIOR) {
            Junior junior = juniorRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.JUNIOR_NOT_FOUND));
            chatRooms = chatRoomRepository.findByJuniorOrderByLastMessageAtDesc(junior);
        } else if (memberType == MemberType.SENIOR) {
            Senior senior = seniorRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
            chatRooms = chatRoomRepository.findBySeniorOrderByLastMessageAtDesc(senior);
        }

        return chatRooms.stream()
            .map(room -> {
                long unreadCount = chatMessageRepository.countByChatRoomIdAndSenderIdNotAndSenderTypeNotAndIsReadFalse(
                    room.getChatRoomId(), userId, memberType);

                Optional<ChatMessage> lastMessage =
                    chatMessageRepository.findTopByChatRoomIdOrderByCreatedAtDesc(room.getChatRoomId());

                ChatRoomSummaryDto.ChatRoomSummaryDtoBuilder builder = ChatRoomSummaryDto.builder()
                    .chatRoomId(room.getChatRoomId())
                    .unreadCount(unreadCount)
                    .chatRoomCondition(room.getCondition())
                    .lastMessage(lastMessage.map(ChatMessage::getContent).orElse(null))
                    .lastMessageAt(lastMessage.map(ChatMessage::getCreatedAt).orElse(null));

                if (memberType == MemberType.JUNIOR) {
                    builder.seniorDetailDto(SeniorDetailDto.from(room.getSenior()))
                        .seniorId(room.getSenior().getSeniorId());
                } else {
                    builder.juniorDetailDto(JuniorDetailDto.from(room.getJunior()))
                        .juniorId(room.getJunior().getJuniorId());
                }
                return builder.build();
            })
            .collect(Collectors.toList());
    }
}
