package com.shinhan.latte.domain.junior.controller;

import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.junior.dto.request.JuniorMyPageRequestDto;
import com.shinhan.latte.domain.junior.service.JuniorService;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.letter.dto.request.LetterRequestDto;
import com.shinhan.latte.domain.letter.dto.response.LetterDetailResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.letter.service.LetterService;
import com.shinhan.latte.domain.member.dto.request.JuniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.service.MemberOnboardingService;
import com.shinhan.latte.global.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@Tag(name = "Junior")
@RequestMapping("/junior")
public class JuniorController {

    private final MemberOnboardingService memberOnboardingService;
    private final LetterService letterService;
    private final JuniorService juniorService;

    @Operation(summary = "청년층 정보 등록", description = "정보 등록 안한 유저 대상으로 진행")
    @PostMapping("/{memberId}/info")
    public ResponseEntity<?> registJuniorOnboarding(@PathVariable Long memberId, @Valid @RequestBody JuniorOnBoardingRequestDto requestDto)
    {
        memberOnboardingService.saveJuniorOnboarding(memberId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "청년 상세 조회", description = "프로필 클릭했을때 볼 수 있는 데이터")
    @GetMapping("/{juniorId}/mypage")
    public JuniorDetailDto getJuniorDetail(@PathVariable Long juniorId)
    {
        return juniorService.getJuniorDetail(juniorId);
    }

    @Operation(summary = "청년 마이페이지 수정")
    @PatchMapping(value = "/{juniorId}/mypage/detail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveMypage(@PathVariable Long juniorId,
        @ModelAttribute @Valid JuniorMyPageRequestDto juniorMyPageDto
    )
    {
        juniorService.saveJuniorMyPage(juniorId, juniorMyPageDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "청년 태그 검색")
    @GetMapping("/tags/search")
    public ResponseEntity<List<String>> searchTags(@RequestParam @NotBlank(message = "검색할 태그를 입력해주세요") String keyword) {
        List<String> tags = juniorService.searchTags(keyword);
        return ResponseEntity.ok(tags);
    }

    @Operation(summary = "사연 작성")
    @PostMapping("/{juniorId}/letter/post")
    public ResponseEntity<?> postLetter(@PathVariable Long juniorId, @RequestBody @Valid LetterRequestDto requestDto)
    {
        letterService.saveLetter(juniorId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 저장되었습니다."));
    }

    @Operation(summary = "사연 수정하기", description = "상태가 WRITING인 사연 한정 수정 가능")
    @PatchMapping("/{letterId}/modify")
    public ResponseEntity<?> modifyLetter(@PathVariable Long letterId, @RequestBody
    @Valid LetterRequestDto requestDto)
    {
        letterService.updateLetter(letterId, requestDto);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 수정되었습니다."));
    }

    @Operation(summary = "사연 이미지 생성하기")
    @PostMapping("/{letterId}/generate/image")
    public ResponseEntity<?> generateLetterImage(@PathVariable Long letterId)
    {
        String url = letterService.generateLetterImage(letterId);
        return ResponseEntity.ok(new Object() {public final String imageUrl = url;});
    }

    @Operation(summary = "사연 전송하기")
    @PostMapping("/{letterId}/send")
    public ResponseEntity<?> sendLetter(@PathVariable Long letterId)
    {
        letterService.sendLetter(letterId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 전송되었습니다."));
    }

    // 사연 삭제
    @Operation(summary = "사연 삭제하기", description = "사연만 삭제. 답변은 삭제 X")
    @DeleteMapping("/{letterId}/delete")
    public ResponseEntity<?> deleteLetter(@PathVariable Long letterId)
    {
        letterService.deleteLetter(letterId);
        return ResponseEntity.ok(ApiResponse.success("성공적으로 삭제되었습니다."));
    }

    @Operation(summary = "작성한 사연 원두 형태로 조회하기", description = "최대 5개까지 조회 가능")
    @GetMapping("{juniorId}/coffee")
    public List<LetterResponseDto> getCoffeeLetter(@PathVariable Long juniorId)
    {
        return letterService.getRecentFiveLettersForJunior(juniorId);
    }

    // 카테고리 안에 필터링
    @Operation(summary = "청년층 글 보관함에서 사연 목록 조회하기 (카테고리 필터링 & 답변상태 필터링 가능)", description = "글 보관함에서 목록 조회")
    @GetMapping("/{juniorId}/category")
    public Page<LetterResponseDto> getCategoryLetterList(
        @PathVariable Long juniorId,
        @RequestParam int answer,
        @RequestParam(value="category", required=false) String category,
        @RequestParam(value="page", defaultValue = "0") int page
        )
    {
        Keyword keyword = null;
        if (category != null && !category.isBlank()) {
            keyword = Keyword.valueOf(category.toUpperCase());
        }
        return juniorService.getFilteredJuniorLetters(juniorId, keyword, answer, page);
    }

    @Operation(summary = "청년 사연 보관함에서 사연 조회", description = "사연에 달린 모든 답변 조회 가능")
    @GetMapping("/{letterId}/detail")
    public LetterDetailResponseDto getLetterDetailJunior(@PathVariable Long letterId)
    {
        return juniorService.getDetailLetterJunior(letterId);
    }

    @Operation(summary = "글 보관함 new 체크")
    @GetMapping("/{juniorId}/is-new")
    public boolean hasNewLetters(@PathVariable Long juniorId) {
        return juniorService.checkNew(juniorId);
    }
}
