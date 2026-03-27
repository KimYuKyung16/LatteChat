package com.shinhan.latte.domain.answer.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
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
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Answer extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "answer_id", updatable = false)
    private Long answerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "letter_id")
    private Letter letter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "senior_id", updatable = false)
    private Senior senior;

    @Lob
    @Column(name = "content")
    @NotNull
    private String content;

    @Column(name = "answer_status")
    @Enumerated(EnumType.STRING)
    private AnswerStatus answerStatus;

    @Column(name = "receive_time")
    private LocalDateTime receiveTime;

    public void unlinkLetter(){
        this.letter = null;
    }
    public void unlinkSenior(){this.senior = null;}
    public void updateReceiveTime()
    {
        this.receiveTime = LocalDateTime.now();
    }
    public void update(String content){
        this.content = content;
    }
    public void updateStatus(AnswerStatus answerStatus){this.answerStatus = answerStatus;}

}
