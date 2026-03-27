package com.shinhan.latte.domain.junior.entity;

import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.tag.entity.JuniorTag;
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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import org.hibernate.annotations.Type;

@Entity
@Getter
@Builder
@Slf4j
@AllArgsConstructor
@Table(name = "junior")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Junior {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "junior_id", unique = true)
    private Long juniorId;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "member_id", updatable = false)
    @NotNull
    private Member member;

    @Column(name = "name")
    @NotNull
    private String name;

    @Column(name = "age")
    @NotNull
    @Enumerated(EnumType.STRING)
    private AgeType age;

    @Column(name = "image")
    private String image;

    @Column(name = "introduce")
    private String introduce;

    @Column(name = "is_premium")
    private boolean isPremium;

    @ManyToMany
    @JoinTable(
        name = "juniors_tag",
        joinColumns = @JoinColumn(name = "junior_id"),
        inverseJoinColumns = @JoinColumn(name = "junior_tag_id")
    )
    private Set<JuniorTag> tags = new HashSet<>();

    @Column(name = "categories", columnDefinition = "json")
    @Type(JsonType.class)
    private List<String> categories;

    @OneToMany(mappedBy = "junior")
    private List<Letter> letters = new ArrayList<>();

    @OneToMany(mappedBy = "junior")
    private List<Comment> comments = new ArrayList<>();

    public void addLetter(Letter letter) {
        letters.add(letter);
        letter.setJunior(this);
    }

    public void updateMyPage(Set<JuniorTag> tags, String image, String introduce, String name) {
        if (image != null && !image.isEmpty()) this.image = image;
        if (tags != null && !tags.isEmpty()) this.tags = tags;
        if (introduce != null && !introduce.isBlank()) this.introduce = introduce;
        if (name != null && !name.isBlank()) this.name = name;
    }

}