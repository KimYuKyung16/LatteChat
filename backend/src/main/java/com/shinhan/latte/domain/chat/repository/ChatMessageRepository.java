package com.shinhan.latte.domain.chat.repository;

import com.shinhan.latte.domain.chat.entity.ChatMessage;
import com.shinhan.latte.domain.member.entity.MemberType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {

    List<ChatMessage> findAllByChatRoomIdOrderByCreatedAtAsc(Long chatRoomId);

    Optional<ChatMessage> findTopByChatRoomIdOrderByCreatedAtDesc(Long chatRoomId);

    List<ChatMessage> findByChatRoomIdAndSenderTypeAndIsReadFalse(Long chatRoomId, MemberType senderType);

    long countByChatRoomIdAndSenderIdNotAndSenderTypeNotAndIsReadFalse(Long chatRoomId, Long userId, MemberType memberType);
}
