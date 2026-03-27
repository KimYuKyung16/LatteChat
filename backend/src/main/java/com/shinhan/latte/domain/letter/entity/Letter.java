package com.shinhan.latte.domain.letter.entity;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import com.shinhan.latte.global.utils.BaseTimeEntity;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Type;

@Entity
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Letter extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "letter_id", unique = true)
    private Long letterId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "junior_id", updatable = false)
    private Junior junior;

    @Builder.Default
    @OneToMany(mappedBy = "letter", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeniorLetter> seniorLetters = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Formula("(select count(a.answer_id) from answer a where a.letter_id = letter_id)")
    private int answerCount;

    @OneToMany(mappedBy = "letter", fetch = FetchType.LAZY)
    private List<Answer> answer;

    @OneToMany(mappedBy = "letter", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    @Column(name = "title")
    @NotNull
    private String title;

    @Lob
    @Column(name = "content")
    @NotNull
    private String content;

    @Column(name = "heart")
    private int heart;

    @Column(name = "view")
    private int view;

    @Column(name = "is_open")
    private boolean isOpen;

    @Column(name = "answer_type", columnDefinition = "json")
    @Type(JsonType.class)
    private List<String> answerType;

    @Column(name= "letter_type")
    @Enumerated(EnumType.STRING)
    private LetterType letterType;

    @Column(name = "letter_status")
    @Enumerated(EnumType.STRING)
    private LetterStatus letterStatus;

    @Column(name = "image")
    private String image;

    // 답변 완료 시점
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    // 사연 보낸 시점
    @Column(name = "post_at")
    private LocalDateTime postAt;

    // 중장년측 사연 받은 시간 ~ 답변 완료 시간까지 기록
    @Column(name = "receive_time")
    private LocalDateTime receiveTime;

    // 청년측 사연 작성한 시간 ~ 사연 전송 시간까지 기록
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 중장년측 answer하면 변경 X
    public void statusChangedTimeSenior()
    {
        this.receiveTime = LocalDateTime.now();
    }

    // 청년측 send하면 변경 X
    public void statusChangedTimeJunior(){this.createTime = LocalDateTime.now();}

    // 답변 완료 되었을 때 시점 기록
    public void saveAnsweredTime() {
        this.letterStatus = LetterStatus.ANSWERED;
        this.answeredAt = LocalDateTime.now();
    }

    // 사연 보냈을 때 시점 기록 -> 왜?
    public void saveSendTime() {
        this.letterStatus = LetterStatus.SENT;
        this.postAt = LocalDateTime.now();
    }
    // 편의 메소드들
    // 이 편지를 선택한 Senior 목록 조회
    public List<Senior> getSelectedBySeniors() {
        return this.seniorLetters.stream()
            .map(SeniorLetter::getSenior)
            .collect(Collectors.toList());
    }

    // 이 편지에 답변한 Senior 목록 조회
    public List<Senior> getAnsweredBySeniors() {
        return this.seniorLetters.stream()
            .filter(SeniorLetter::isAnswered)
            .map(SeniorLetter::getSenior)
            .collect(Collectors.toList());
    }

    // 선택한 Senior 수 조회
    public int getSelectedSeniorCount() {
        return this.seniorLetters.size();
    }

    // 답변 완료한 Senior 수 조회
    public int getAnsweredSeniorCount() {
        return (int) this.seniorLetters.stream()
            .filter(SeniorLetter::isAnswered)
            .count();
    }
    public void assignCategory(Category category) {
        this.category = category;
    }
    public void increaseView(){this.view = view + 1;}
    public void increaseHeart(){this.heart = heart + 1;}
    public void decreaseHeart(){this.heart = heart - 1;}
    public void updateStatus(LetterStatus letterStatus) { this.letterStatus = letterStatus; }
    public void saveImage(String image){this.image = image;}
    public void update(Category category, String title, String content, Boolean isOpen, List<String> answerType)
    {
        if(category != null) this.category = category;
        if(title != null) this.title = title;
        if(content != null) this.content = content;
        if(answerType != null) this.answerType = answerType;
        if(isOpen != null) this.isOpen = isOpen;
    }
    public void addAnswer(Answer answer) {
        this.answer.add(answer); // Letter 측 컬렉션
    }
    public void updateType(LetterType letterType){this.letterType = letterType;}
}
