package com.shinhan.latte.domain.comment.service;

import com.shinhan.latte.domain.comment.dto.request.CommentModifyDto;
import com.shinhan.latte.domain.comment.dto.request.CommentRequestDto;
import com.shinhan.latte.domain.comment.dto.response.CommentResponseDto;
import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.comment.repository.CommentRepository;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final LetterRepository letterRepository;
    private final JuniorRepository juniorRepository;
    private final SeniorRepository seniorRepository;
    private final RedisTemplate<String, String> redisTemplate;

    // 댓글 리스트 가져오기
    @Transactional(readOnly = true)
    public Page<CommentResponseDto> getCommentsByLetterId(Long letterId, Long userId, MemberType memberType, int page, String sortKey) {
        Sort sort = switch (sortKey) {
            case "heart" -> Sort.by(Sort.Direction.DESC, "heart");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        Pageable pageable = PageRequest.of(page, 10, sort);
        Page<Comment> comments = commentRepository.findByLetterAndParentIsNull(letter, pageable);

        return comments.map(comment -> {
            String key = "comment:like:" + comment.getCommentId() + ":" + userId + ":" + memberType;
            boolean liked = redisTemplate.hasKey(key);
            return CommentResponseDto.from(comment, liked);
        });
    }

    // 댓글 달기
    public void addComment(Long letterId, CommentRequestDto requestDto) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        Comment comment;

        if (requestDto.memberType() == MemberType.JUNIOR) {
            Junior junior = juniorRepository.findById(requestDto.juniorId())
                .orElseThrow(() -> new CustomException(ErrorCode.JUNIOR_NOT_FOUND));

            comment = Comment.builder()
                .letter(letter)
                .isEdit(false)
                .comment(requestDto.comment())
                .junior(junior)   // 주니어만 세팅
                .build();
        } else if (requestDto.memberType() == MemberType.SENIOR) {
            Senior senior = seniorRepository.findById(requestDto.seniorId())
                .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));

            comment = Comment.builder()
                .letter(letter)
                .isEdit(false)
                .comment(requestDto.comment())
                .senior(senior)   // 시니어만 세팅
                .build();
        } else {
            throw new CustomException(ErrorCode.INVALID_USER_TYPE);
        }

        if (requestDto.parentId() != null) { // 대댓글인 경우
            Comment parent = commentRepository.findById(requestDto.parentId())
                .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));
            parent.addChild(comment);
        }

        commentRepository.save(comment); // 영속성 추가
    }

    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));

        // 부모 댓글과 연결 끊기
        if (comment.getParent() != null) {
            comment.getParent().getChildren().remove(comment);
        }

        // children(답글)들은 남기고, parent 필드 null 처리
        for (Comment child : comment.getChildren()) {
            child.setParent(null);
        }

        // 댓글 삭제
        commentRepository.delete(comment);
    }

    @Transactional
    public void modifyComment(Long commentId, CommentModifyDto requestDto) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));

        comment.updateComment(requestDto.comment());
    }

    @Transactional
    public void toggleHeart(Long commentId, Long userId, MemberType memberType) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));
        String key = "comment:like:" + commentId + ":" + userId + ":" + memberType;
        if (redisTemplate.hasKey(key)) {
            redisTemplate.delete(key); // 좋아요 취소
            comment.decreaseHeart();
        } else {
            redisTemplate.opsForValue().set(key, "true"); // 좋아요 추가
            comment.increaseHeart();
        }
    }
}
