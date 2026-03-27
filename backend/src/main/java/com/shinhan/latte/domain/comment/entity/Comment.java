package com.shinhan.latte.domain.comment.entity;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.global.utils.BaseTimeEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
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
public class Comment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id", updatable = false)
    private Long commentId;

    @ManyToOne
    @JoinColumn(name = "letter_id")
    private Letter letter;

    @ManyToOne
    @JoinColumn(name = "junior_id")
    private Junior junior;

    @ManyToOne
    @JoinColumn(name = "senior_id")
    private Senior senior;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Comment parent; // 부모 댓글 (null이면 최상위 댓글)

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> children = new ArrayList<>();

    @Column(name = "comment")
    private String comment;

    @Column(name = "heart")
    private int heart;

    @Column(name = "id_edit")
    private boolean isEdit;

    public void addChild(Comment child) {
        children.add(child);
        child.setParent(this);
    }

    public int getTotalReplyCount() {
        return children.stream()
            .mapToInt(child -> 1 + child.getTotalReplyCount()) // 자기 자신 + 하위 재귀
            .sum();
    }

    public void updateComment(String comment)
    {
        if(comment != null){this.comment = comment;}
        this.isEdit = true;
    }

    public void increaseHeart() {
        this.heart = heart + 1;
    }
    public void decreaseHeart() {
        this.heart = heart - 1;
    }
}