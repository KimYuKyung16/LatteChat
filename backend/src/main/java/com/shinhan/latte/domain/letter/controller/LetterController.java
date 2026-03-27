package com.shinhan.latte.domain.letter.controller;

import com.shinhan.latte.domain.answer.service.AnswerService;
import com.shinhan.latte.domain.image.dto.response.OpenAiImageResponseDto;
import com.shinhan.latte.domain.image.service.ImageService;
import com.shinhan.latte.domain.letter.dto.request.LetterRequestDto;
import com.shinhan.latte.domain.letter.dto.response.LetterAllResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterDetailResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterSeniorDetailResponseDto;
import com.shinhan.latte.domain.letter.service.LetterService;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.global.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "Letter")
@RequestMapping("/letter")
public class LetterController {

    private final LetterService letterService;
    private final AnswerService answerService;


    @Operation(summary = "사연 공감 누르기")
    @PatchMapping("/{letterId}/{userId}/heart")
    public ResponseEntity<?> heart(@PathVariable Long letterId, @PathVariable Long userId, @RequestParam MemberType memberType)
    {
        letterService.toggleHeart(letterId, userId, memberType);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 반영되었습니다."));
    }

    @Operation(summary = "답변 채택하기")
    @PatchMapping("/{letterId}/{answerId}/adopt")
    public ResponseEntity<?> adoptLetter(@PathVariable Long letterId, @PathVariable Long answerId)
    {
        answerService.adoptAnswer(letterId, answerId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 반영되었습니다."));
    }
}
