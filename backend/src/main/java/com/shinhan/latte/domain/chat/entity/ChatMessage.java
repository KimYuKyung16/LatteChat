package com.shinhan.latte.domain.chat.entity;

import com.shinhan.latte.domain.member.entity.MemberType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Slf4j
public class ChatMessage {
        @Id
        @Field("_id")
        private String chatId;
        private Long chatRoomId;
        private String content;
        private LocalDateTime createdAt;
        private Long senderId;
        private MemberType senderType; // SENIOR, JUNIOR
        private boolean isRead;
        private LocalDateTime readAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        // chatId가 null이거나 빈 값이면 경고 로그
        if (chatId == null || chatId.trim().isEmpty()) {
            throw new IllegalStateException("ChatMessage의 chatId가 null이거나 빈 값입니다!");
        }

        log.debug("ChatMessage PrePersist - chatId: {}", chatId);
    }

    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
}