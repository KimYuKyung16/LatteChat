package com.shinhan.latte.domain.letter.entity;

import com.shinhan.latte.domain.senior.entity.Senior;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class LetterHistory {

    @Id
    @Column(name = "historyId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long history_id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Letter letter;

    @ManyToOne(fetch = FetchType.LAZY)
    private Senior senior;

    private LocalDateTime assignedAt;

}
