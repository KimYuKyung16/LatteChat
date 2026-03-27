package com.shinhan.latte.domain.seniorLetter.entity;

import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.senior.entity.Senior;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "senior_letter")
public class SeniorLetter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "senior_letter_id")
    private Long seniorLetterId;

    // 양방향 연관관계 설정 메소드들
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "senior_id", nullable = false)
    private Senior senior;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "letter_id", nullable = false)
    private Letter letter;

    @Column(name = "selected_at")
    @Builder.Default
    private LocalDateTime selectedAt = LocalDateTime.now();

    @Column(name = "is_answered")
    @Builder.Default
    private boolean isAnswered = false;

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    // 편의 생성자
    public SeniorLetter(Senior senior, Letter letter) {
        this.senior = senior;
        this.letter = letter;
        this.selectedAt = LocalDateTime.now();
        this.isAnswered = false;
    }

    // 답변 완료 처리 메소드
    public void markAsAnswered() {
        this.isAnswered = true;
        this.answeredAt = LocalDateTime.now();
    }

    // 답변 완료 해제 (필요한 경우)
    public void markAsNotAnswered() {
        this.isAnswered = false;
        this.answeredAt = null;
    }


}
