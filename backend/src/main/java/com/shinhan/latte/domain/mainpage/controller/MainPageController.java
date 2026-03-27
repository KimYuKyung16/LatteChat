package com.shinhan.latte.domain.mainpage.controller;

import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.comment.dto.response.CommentResponseDto;
import com.shinhan.latte.domain.comment.service.CommentService;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.letter.dto.response.LetterAllResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterMainResponseDto;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.letter.service.LetterService;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.dto.response.SeniorProfileDto;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.domain.senior.service.SeniorService;
import com.shinhan.latte.domain.seniorLetter.repository.SeniorLetterRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@Tag(name = "main")
@RequestMapping("/main")
public class MainPageController {

    private final LetterService letterService;
    private final SeniorService seniorService;
    private final CommentService commentService;

    @Operation(summary = "카테고리 별 게시물 조회하기 + 최신순, 조회순 필터링 가능")
    @GetMapping("/list")
    public Page<LetterMainResponseDto> getCategoryLetterList(
        @RequestParam(value="page", defaultValue = "0") int page,
        @RequestParam String filter,
        @RequestParam (value = "category", required = false) String category,
        @RequestParam(value="userId", required = false) Long userId,
        @RequestParam(value="memberType", required = false) MemberType memberType)
    {
        Keyword keyword = null;
        if (category != null && !category.isBlank()) {
            keyword = Keyword.valueOf(category.toUpperCase());
        }
        return letterService.getCategoryLetterList(page, filter, keyword, userId, memberType);
    }

    @Operation(summary = "커뮤니티 특정 사연 조회하기")
    @GetMapping("/{letterId}/detail/all")
    public LetterAllResponseDto getDetailLetter(
        @PathVariable Long letterId,
        @RequestParam(value="userId", required = false) Long userId,
        @RequestParam(value="memberType", required = false) MemberType memberType
    )
    {
        return letterService.getLetterInPost(letterId, userId, memberType);
    }

    @Operation(summary = "사연 댓글 조회하기")
    @GetMapping("/{letterId}/comments")
    public Page<CommentResponseDto> getComments(
        @PathVariable Long letterId,
        @RequestParam(value="userId", required = false) Long userId,
        @RequestParam(value="memberType", required = false) MemberType memberType,
        @RequestParam(value="page", defaultValue = "0") int page,
        @RequestParam(defaultValue = "createdAt") String sort
    ) {
        return commentService.getCommentsByLetterId(letterId, userId, memberType, page, sort);
    }

    @Operation(summary = "이달의 바리스타", description = "채택수 높은순으로 3명 보여주기")
    @GetMapping("/best/senior")
    public List<SeniorProfileDto> getBestSenior()
    {
        return seniorService.getBestSenior();
    }

}
