package com.shinhan.latte.domain.comment.repository;

import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.letter.entity.Letter;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByLetterAndParentIsNull(Letter letter, Pageable pageable); // 최상위 댓글만 조회
}
