package com.shinhan.latte.domain.comment.dto.response;

import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record CommentResponseDto(
    Long commentId,
    JuniorDetailDto juniorDetailDto,
    SeniorDetailDto seniorDetailDto,
    String comment,
    int heart,
    int replyCount,
    LocalDateTime createdAt,
    boolean isEdit,
    boolean liked,
    List<CommentResponseDto> replies
) {
    public static CommentResponseDto from(Comment comment) {
        JuniorDetailDto juniorDto = (comment.getJunior() != null) ? JuniorDetailDto.from(comment.getJunior()) : null;
        SeniorDetailDto seniorDto = (comment.getSenior() != null) ? SeniorDetailDto.from(comment.getSenior()) : null;

        List<CommentResponseDto> replies = comment.getChildren().stream()
            .map(CommentResponseDto::from)
            .toList();

        return CommentResponseDto.builder()
            .commentId(comment.getCommentId())
            .juniorDetailDto(juniorDto)
            .seniorDetailDto(seniorDto)
            .comment(comment.getComment())
            .heart(comment.getHeart())
            .createdAt(comment.getCreatedAt())
            .replyCount(comment.getTotalReplyCount())
            .replies(replies)
            .build();
    }
    public static CommentResponseDto from(Comment comment, boolean liked) {
        JuniorDetailDto juniorDto = (comment.getJunior() != null) ? JuniorDetailDto.from(comment.getJunior()) : null;
        SeniorDetailDto seniorDto = (comment.getSenior() != null) ? SeniorDetailDto.from(comment.getSenior()) : null;

        List<CommentResponseDto> replies = comment.getChildren().stream()
            .map(CommentResponseDto::from)
            .toList();

        return CommentResponseDto.builder()
            .commentId(comment.getCommentId())
            .juniorDetailDto(juniorDto)
            .seniorDetailDto(seniorDto)
            .comment(comment.getComment())
            .heart(comment.getHeart())
            .createdAt(comment.getCreatedAt())
            .replyCount(comment.getTotalReplyCount())
            .replies(replies)
            .liked(liked)
            .build();
    }

}
