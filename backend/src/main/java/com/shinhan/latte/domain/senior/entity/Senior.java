package com.shinhan.latte.domain.senior.entity;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.category.entity.SeniorCategory;
import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import com.shinhan.latte.domain.tag.entity.SeniorTag;
import com.shinhan.latte.domain.workExperience.entity.WorkExperience;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import com.shinhan.latte.domain.member.entity.AgeType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Entity
@Getter
@Builder
@Slf4j
@AllArgsConstructor
@Table(name = "senior")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Senior {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "senior_id", unique = true)
    private Long seniorId;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "member_id", updatable = false)
    @NotNull
    private Member member;

    @Column(name = "name")
    @NotNull
    private String name;

    @Column(name = "image")
    private String image;

    @ManyToMany
    @JoinTable(
        name = "seniors_tag",
        joinColumns = @JoinColumn(name = "senior_id"),
        inverseJoinColumns = @JoinColumn(name = "senior_tag_id")
    )
    private Set<SeniorTag> tags = new HashSet<>();

    @Column(name = "introduce")
    private String introduce;

    @Column(name = "age")
    @Enumerated(EnumType.STRING)
    @NotNull
    private AgeType age;

    @Column(name = "adopt")
    private int adopt;

    @Column(name = "point")
    private int point;

    @Column(name = "is_premium")
    private boolean isPremium;

    @Builder.Default
    @OneToMany(mappedBy = "senior", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkExperience> workExperiences = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "senior", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeniorCategory> seniorCategories = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "senior", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeniorLetter> selectedLetters = new ArrayList<>();

    @OneToMany(mappedBy = "senior")
    private List<Answer> answers = new ArrayList<>();

    @OneToMany(mappedBy = "senior", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    public void increaseAdopt()
    {
        this.adopt = adopt + 1;
    }

    public void updateMyPage(Set<SeniorTag> tags, String image, String name, String introduce)
    {
        if (image != null && !image.isEmpty()) this.image = image;
        if (tags != null && !tags.isEmpty()) this.tags = tags;
        if (introduce != null && !introduce.isBlank()) this.introduce = introduce;
        if (name != null && !name.isBlank()) this.name = name;
    }

    // 사연 선택 메소드
    public void selectLetter(Letter letter) {
        // 이미 선택한 편지인지 확인
        boolean alreadySelected = this.selectedLetters.stream()
            .anyMatch(sl -> sl.getLetter().equals(letter));

        if (!alreadySelected) {
            SeniorLetter seniorLetter = new SeniorLetter(this, letter);
            selectedLetters.add(seniorLetter);
            letter.getSeniorLetters().add(seniorLetter);
        }
        else {
            throw new CustomException(ErrorCode.ALREADY_PICK_LETTER);
        }
    }

    // 선택한 사연 해제
    public void unselectLetter(Letter letter) {
        SeniorLetter seniorLetter = this.selectedLetters.stream()
            .filter(sl -> sl.getLetter().equals(letter))
            .findFirst()
            .orElse(null);

        if (seniorLetter != null) {
            this.selectedLetters.remove(seniorLetter);
            letter.getSeniorLetters().remove(seniorLetter);
        }
    }

    // 사연 답변하기 (답변 완료 처리)
    public void answerLetter(Letter letter) {
        SeniorLetter seniorLetter = this.selectedLetters.stream()
            .filter(sl -> sl.getLetter().equals(letter))
            .findFirst()
            .orElse(null);

        if (seniorLetter != null) {
            seniorLetter.markAsAnswered();
        }
    }

    // 선택한 편지 목록 조회 (편의 메소드)
    public List<Letter> getSelectedLetterList() {
        return this.selectedLetters.stream()
            .map(SeniorLetter::getLetter)
            .collect(Collectors.toList());
    }

    // 답변 완료한 편지 목록 조회
    public List<Letter> getAnsweredLetters() {
        return this.selectedLetters.stream()
            .filter(SeniorLetter::isAnswered)
            .map(SeniorLetter::getLetter)
            .collect(Collectors.toList());
    }

    // 답변 대기중인 편지 목록 조회
    public List<Letter> getPendingLetters() {
        return this.selectedLetters.stream()
            .filter(sl -> !sl.isAnswered())
            .map(SeniorLetter::getLetter)
            .collect(Collectors.toList());
    }

    public void addPoint(int add) {
        this.point = point + add;
    }
}
