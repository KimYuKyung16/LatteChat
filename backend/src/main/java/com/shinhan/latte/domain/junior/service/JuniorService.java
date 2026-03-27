package com.shinhan.latte.domain.junior.service;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.category.repository.CategoryRepository;
import com.shinhan.latte.domain.image.service.S3Uploader;
import com.shinhan.latte.domain.junior.dto.request.JuniorMyPageRequestDto;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.letter.dto.response.LetterDetailResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.tag.entity.JuniorTag;
import com.shinhan.latte.domain.tag.repository.JuniorTagRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class JuniorService {

    private final JuniorRepository juniorRepository;
    private final S3Uploader s3Uploader;
    private final LetterRepository letterRepository;
    private final CategoryRepository categoryRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final JuniorTagRepository juniorTagRepository;

    public JuniorDetailDto getJuniorDetail(Long juniorId) {
        Junior junior = juniorRepository.findById(juniorId)
            .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));

        return JuniorDetailDto.from(junior);
    }

    @Transactional
    public void saveJuniorMyPage(Long juniorId, JuniorMyPageRequestDto requestDto) {
        Junior junior = juniorRepository.findById(juniorId)
            .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));

        // 프로필 이미지 수정
        String uploadedImage = junior.getImage();

        if (requestDto.image() != null && !requestDto.image().isEmpty()) {
            // 이미지 있으면 삭제하고 다시 저장
            if (uploadedImage != null && !uploadedImage.isEmpty()) {
                s3Uploader.deleteImage(uploadedImage);
            }
            try {
                uploadedImage = s3Uploader.uploadImage(requestDto.image());
            } catch (IOException e) {
                throw new RuntimeException("이미지 업로드 실패");
            }
        }

        // 태그 추가
        Set<JuniorTag> updatedTags = new HashSet<>();
        if (requestDto.tag() != null && !requestDto.tag().isEmpty()) {
            updatedTags = requestDto.tag().stream()
                .map(tagName -> juniorTagRepository.findByName(tagName)
                    .orElseGet(() -> juniorTagRepository.save(
                        JuniorTag.builder().name(tagName).build()
                    )))
                .collect(Collectors.toSet());
        }

        // 업데이트
        junior.updateMyPage(
            updatedTags,
            uploadedImage,
            requestDto.introduce(),
            requestDto.name()
        );

    }

    // 태그 검색
    @Transactional(readOnly = true)
    public List<String> searchTags(String keyword) {
        return juniorTagRepository.findByNameContainingIgnoreCase(keyword)
            .stream()
            .map(JuniorTag::getName)
            .toList();
    }

    // 청년층 카테고리 별 조회 (답변상태에 따른 필터링)
    public Page<LetterResponseDto> getFilteredJuniorLetters(Long juniorId, Keyword category1, int answer, int page) {

        Junior junior = juniorRepository.findById(juniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.JUNIOR_NOT_FOUND));

        Page<Letter> letters = null;
        Pageable pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

        // 카테고리 없이 조회할 때 (전체글)
        if(category1 == null)
        {
            // 카테고리 없는 전체글
            if(answer == 0)
            {
                // 전체글 조회 (카테고리 전체글)
                letters = letterRepository.findByJunior(junior, pageable);
            }
            else if(answer == 1)
            {
                // 답변 대기중
                letters = letterRepository.findByJuniorAndLetterStatus(
                    junior,
                    LetterStatus.SENT,
                    pageable
                );
            }
            else if(answer == 2)
            {
                // 저장된 사연
                letters = letterRepository.findByJuniorAndLetterStatus(
                    junior,
                    LetterStatus.WRITING,
                    pageable
                );
            }
            else if(answer == 3)
            {
                // 채택 완료
                List<LetterStatus> included = List.of(
                    LetterStatus.ADOPTED,
                    LetterStatus.MATCHED
                );
                letters = letterRepository.findByJuniorAndLetterStatusIn(
                    junior,
                    included,
                    pageable
                );
            }
            else if(answer == 4)
            {
                // 답변 완료
                letters = letterRepository.findByJuniorAndLetterStatus(
                    junior,
                    LetterStatus.ANSWERED,
                    pageable
                );
            }
            else
            {
                throw new CustomException(ErrorCode.INVALID_REQUEST);
            }
        }
        else
        {
            // 카테고리랑 같이 조회할 때
            Category category = categoryRepository.findByCategory(category1)
                .orElse(null);

            if(answer == 0)
            {
                // 전체글 조회 (카테고리 전체글)
                letters = letterRepository.findByJuniorAndCategory(junior, category, pageable);
            }
            else if(answer == 1)
            {
                // 답변 대기중
                letters = letterRepository.findByJuniorAndLetterStatusAndCategory(
                    junior,
                    LetterStatus.SENT,
                    category,
                    pageable
                );
            }
            else if(answer == 2)
            {
                // 저장된 사연
                letters = letterRepository.findByJuniorAndLetterStatusAndCategory(
                    junior,
                    LetterStatus.WRITING,
                    category,
                    pageable
                );
            }
            else if(answer == 3)
            {
                // 채택 완료
                List<LetterStatus> included = List.of(
                    LetterStatus.ADOPTED,
                    LetterStatus.MATCHED
                );
                letters = letterRepository.findByJuniorAndLetterStatusInAndCategory(
                    junior,
                    included,
                    category,
                    pageable
                );
            }
            else if(answer == 4)
            {
                // 답변 완료
                letters = letterRepository.findByJuniorAndLetterStatusAndCategory(
                    junior,
                    LetterStatus.ANSWERED,
                    category,
                    pageable
                );
            }
            else
            {
                throw new CustomException(ErrorCode.INVALID_REQUEST);
            }
        }
        List<LetterResponseDto> dtoList = letters.getContent().stream()
            .map(letter -> {
                String key = "letter:isAnswer:" + junior.getJuniorId() + ":" + letter.getLetterId();
                Boolean isNew = redisTemplate.hasKey(key);
                return LetterResponseDto.from(letter, junior, isNew);
            })
            .toList();

        return new PageImpl<>(dtoList, letters.getPageable(), letters.getTotalElements());
    }
    // 특정 사연 조회 (보관함)
    public LetterDetailResponseDto getDetailLetterJunior(Long letterId) {

        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));
        JuniorDetailDto juniorDetailDto = JuniorDetailDto.from(letter.getJunior());

        // 사연 확인하면 new 상태 삭제
        redisTemplate.delete("letter:isAnswer:" + letter.getJunior().getJuniorId() + ":" + letterId);

        return LetterDetailResponseDto.from(letter, juniorDetailDto);
    }

    // answer 사연 new 조회
    public boolean checkNew(Long juniorId) {

        Set<String> keys = redisTemplate.keys("letter:isAnswer:" + juniorId + ":*");

        // key가 하나라도 있으면 true, 없으면 false
        return keys != null && !keys.isEmpty();
    }

}
