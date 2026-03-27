package com.shinhan.latte.domain.chat.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.global.utils.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chat_room")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_room_id", unique = true)
    private Long chatRoomId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "senior_id", updatable = false)
    private Senior senior;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "junior_id", updatable = false)
    private Junior junior;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime acceptedAt;

    @Column
    private LocalDateTime lastMessageAt;

    @Column(name = "chat_room_condition")
    @Enumerated(EnumType.STRING)
    private ChatRoomCondition condition;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        condition = ChatRoomCondition.WAITING;
    }

    public void accept() {
        this.condition = ChatRoomCondition.ACTIVE;
        this.acceptedAt = LocalDateTime.now();
    }

    public void reject()
    {
        this.condition = ChatRoomCondition.INACTIVE;
    }

    public void updateLastMessageTime() {
        this.lastMessageAt = LocalDateTime.now();
    }
}
