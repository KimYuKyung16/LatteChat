package com.shinhan.latte.domain.comment.controller;

import com.shinhan.latte.domain.comment.dto.request.CommentModifyDto;
import com.shinhan.latte.domain.comment.dto.request.CommentRequestDto;
import com.shinhan.latte.domain.comment.service.CommentService;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.global.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Comment")
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "댓글 작성하기")
    @PostMapping("/{letterId}/comment")
    public ResponseEntity<?> postComment(@PathVariable Long letterId, @RequestBody @Valid CommentRequestDto requestDto)
    {
        commentService.addComment(letterId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "댓글 수정하기")
    @PatchMapping("/{commentId}/modify")
    public ResponseEntity<?> modifyComment(@PathVariable Long commentId, @RequestBody @Valid CommentModifyDto requestDto)
    {
        commentService.modifyComment(commentId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 수정되었습니다."));
    }

    @Operation(summary = "댓글 삭제하기")
    @DeleteMapping("/{commentId}/delete")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId)
    {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 삭제되었습니다."));
    }

    @Operation(summary = "댓글 하트 누르기")
    @PatchMapping("/{commentId}/heart")
    public ResponseEntity<?> heartComment(@PathVariable Long commentId, @RequestParam Long userId, @RequestParam MemberType memberType)
    {
        commentService.toggleHeart(commentId, userId, memberType);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 반영되었습니다."));
    }
}
