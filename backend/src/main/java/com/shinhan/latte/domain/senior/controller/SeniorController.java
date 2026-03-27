package com.shinhan.latte.domain.senior.controller;

import com.shinhan.latte.domain.answer.dto.request.AnswerRequestDto;
import com.shinhan.latte.domain.answer.service.AnswerService;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterSeniorDetailResponseDto;
import com.shinhan.latte.domain.letter.service.LetterService;
import com.shinhan.latte.domain.member.dto.request.SeniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.service.MemberOnboardingService;
import com.shinhan.latte.domain.senior.dto.request.SeniorMyPageRequestDto;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import com.shinhan.latte.domain.senior.service.SeniorService;
import com.shinhan.latte.domain.workExperience.dto.request.WorkExperienceRequestDto;
import com.shinhan.latte.domain.workExperience.service.WorkExperienceService;
import com.shinhan.latte.global.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Senior")
@RequestMapping("/senior")
public class SeniorController {

    private final MemberOnboardingService memberOnboardingService;
    private final LetterService letterService;
    private final WorkExperienceService workExperienceService;
    private final AnswerService answerService;
    private final SeniorService seniorService;

    @Operation(summary = "중장년층 정보 등록", description = "정보 등록 안한 유저 대상으로 진행")
    @PostMapping("/{memberId}/info")
    public Long registSeniorOnboarding(@PathVariable Long memberId, @Valid @RequestBody SeniorOnBoardingRequestDto requestDto)
    {
        return memberOnboardingService.saveSeniorOnboarding(memberId, requestDto);
    }

    @Operation(summary = "중장년층 선택한 사연 갯수")
    @GetMapping("/{seniorId}/count")
    public Long selectLetterCount(@PathVariable Long seniorId)
    {
        return letterService.countLetter(seniorId);
    }

    @Operation(summary = "중장년층 경력 인증", description = "특정 카테고리인 유저는 필수 입력 ")
    @PostMapping("/{seniorId}/job")
    public ResponseEntity<?> jobConfirm(@PathVariable Long seniorId, @RequestBody WorkExperienceRequestDto requestDto)
    {
        workExperienceService.saveSeniorExperience(seniorId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "중장년 상세 조회", description = "프로필 클릭했을때 볼 수 있는 데이터")
    @GetMapping("/{seniorId}/mypage")
    public SeniorDetailDto getSeniorDetail(@PathVariable Long seniorId)
    {
        return seniorService.getSeniorDetail(seniorId);
    }

    @Operation(summary = "중장년 마이페이지 수정")
    @PatchMapping(value = "/{seniorId}/mypage/detail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveMypage(@PathVariable Long seniorId,
        @ModelAttribute @Valid SeniorMyPageRequestDto seniorMyPageDto
    )
    {
        seniorService.saveSeniorMyPage(seniorId, seniorMyPageDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "중장년 태그 검색")
    @GetMapping("/tags/search")
    public ResponseEntity<List<String>> searchTags(@RequestParam @NotBlank(message = "검색할 태그를 입력해주세요.") String keyword) {
        List<String> tags = seniorService.searchTags(keyword);
        return ResponseEntity.ok(tags);
    }

    @Operation(summary = "중장년 사연 탐색하기", description = "자신의 카테고리에 속한 사연을 랜덤으로 하나씩 받아옴")
    @GetMapping("/{seniorId}/letter")
    public Page<LetterResponseDto> getLetter(@RequestParam(value="page", defaultValue = "0") int page, @PathVariable Long seniorId)
    {
        return letterService.getRandomLetter(page, seniorId);
    }

    @Operation(summary = "중장년 사연 선택하기")
    @GetMapping("/{seniorId}/{letterId}/pick")
    public ResponseEntity<?> getLetter(@PathVariable Long seniorId, @PathVariable Long letterId)
    {
        letterService.getLetter(seniorId, letterId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "답변 저장")
    @PostMapping("/{seniorId}/{letterId}/answer/save")
    public ResponseEntity<?> saveAnswer(@PathVariable Long seniorId, @PathVariable Long letterId, @RequestBody @Valid AnswerRequestDto requestDto)
    {
        answerService.answerForLetter(seniorId, letterId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "답변 수정")
    @PatchMapping("/{letterId}/{answerId}/answer/modify")
    public ResponseEntity<?> modifyAnswer(@PathVariable Long letterId, @PathVariable Long answerId, @RequestBody @Valid AnswerRequestDto requestDto)
    {
        answerService.modifyAnswer(letterId, answerId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 수정되었습니다."));
    }

    @Operation(summary = "답변 전송")
    @PatchMapping("/{letterId}/{answerId}/answer/transmit")
    public ResponseEntity<?> transmitAnswer(@PathVariable Long letterId, @PathVariable Long answerId)
    {
        answerService.transmitAnswer(letterId, answerId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 전송되었습니다."));
    }

    @Operation(summary = "답변 삭제")
    @DeleteMapping("/{answerId}/delete")
    public ResponseEntity<?> deleteAnswer(Long answerId)
    {
        answerService.deleteAnswer(answerId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 삭제되었습니다."));
    }

    @Operation(summary = "중장년층 글 보관함에서 사연 목록 조회하기 (카테고리 필터링 & 답변상태 필터링 가능)", description = "글 보관함에서 목록 조회")
    @GetMapping("/{seniorId}/category")
    public Page<LetterResponseDto> getCategoryLetterList(
        @PathVariable Long seniorId,
        @RequestParam int answer,
        @RequestParam(value="category", required=false) String category,
        @RequestParam(value="page", defaultValue = "0") int page
        )
    {
        Keyword keyword = null;
        if (category != null && !category.isBlank()) {
            keyword = Keyword.valueOf(category.toUpperCase());
        }
        return seniorService.getFilteredSeniorLetters(seniorId, keyword, answer, page);
    }

    @Operation(summary = "중장년 사연 보관함에서 사연 조회", description = "자신이 쓴 답변만 보임")
    @GetMapping("/{letterId}/{seniorId}/detail")
    public LetterSeniorDetailResponseDto getLetterDetailSenior(@PathVariable Long letterId, @PathVariable Long seniorId)
    {
        return seniorService.getDetailLetterSenior(letterId, seniorId);
    }

    @Operation(summary = "글 보관함 new 체크")
    @GetMapping("/{seniorId}/is-new")
    public boolean hasNewLetters(@PathVariable Long seniorId) {
        return seniorService.checkNew(seniorId);
    }
}
