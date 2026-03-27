package com.shinhan.latte.domain.senior.service;

import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.repository.AnswerRepository;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.category.repository.CategoryRepository;
import com.shinhan.latte.domain.image.service.S3Uploader;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.dto.response.LetterSeniorDetailResponseDto;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.senior.dto.request.SeniorMyPageRequestDto;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import com.shinhan.latte.domain.senior.dto.response.SeniorProfileDto;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.domain.tag.entity.SeniorTag;
import com.shinhan.latte.domain.tag.repository.SeniorTagRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.io.IOException;
import java.util.Collections;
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
public class SeniorService {

    private final SeniorRepository seniorRepository;
    private final S3Uploader s3Uploader;
    private final LetterRepository letterRepository;
    private final CategoryRepository categoryRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final AnswerRepository answerRepository;
    private final SeniorTagRepository seniorTagRepository;

    public List<SeniorProfileDto> getBestSenior() {
        List<Senior> seniors = seniorRepository.findTop3ByOrderByAdoptDesc();

        if(seniors.isEmpty()){return Collections.emptyList();}

        return seniors.stream()
            .map(SeniorProfileDto::from)
            .toList();
    }

    public SeniorDetailDto getSeniorDetail(Long seniorId) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(()->new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        return SeniorDetailDto.from(senior);
    }

    @Transactional
    public void saveSeniorMyPage(Long seniorId, SeniorMyPageRequestDto requestDto) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        // 프로필 이미지 수정
        String uploadedImage = senior.getImage();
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
        Set<SeniorTag> updatedTags = new HashSet<>();
        if (requestDto.tag() != null && !requestDto.tag().isEmpty()) {
            updatedTags = requestDto.tag().stream()
                .map(tagName -> seniorTagRepository.findByName(tagName)
                    .orElseGet(() -> seniorTagRepository.save(
                        SeniorTag.builder().name(tagName).build()
                    )))
                .collect(Collectors.toSet());
        }

        // 업데이트
        senior.updateMyPage(
            updatedTags,
            uploadedImage,
            requestDto.name(),
            requestDto.introduce()
        );

    }

    // 태그 검색
    @Transactional(readOnly = true)
    public List<String> searchTags(String keyword) {
        return seniorTagRepository.findByNameContainingIgnoreCase(keyword)
            .stream()
            .map(SeniorTag::getName)
            .toList();
    }

    // 중장년층 카테고리 별 조회 (답변상태에 따른 필터링)
    public Page<LetterResponseDto> getFilteredSeniorLetters(Long seniorId, Keyword category1, int answer, int page) {

        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        Page<Letter> letters = null;
        Pageable pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

        if(category1 == null)
        {
            if(answer == 0)
            {
                // 전체글 조회 (카테고리 전체글)
                letters = letterRepository.findBySeniorLetters_Senior(senior, pageable);
            }
            else if(answer == 1)
            {
                // 답변 대기중
                letters = letterRepository.findBySeniorWithAnswerStatus(
                    senior,
                    AnswerStatus.WAITING,
                    pageable
                );
            }
            else if(answer == 2)
            {
                // 저장된 답변
                letters = letterRepository.findBySeniorWithAnswerStatus(
                    senior,
                    AnswerStatus.SAVED,
                    pageable
                );
            }
            else if(answer == 3)
            {
                // 채택 완료
                List<AnswerStatus> included = List.of(
                    AnswerStatus.ADOPTED,
                    AnswerStatus.MATCHED
                );
                letters = letterRepository.findBySeniorWithAnswerStatusIn(
                    senior,
                    included,
                    pageable
                );
            }
            else if(answer == 4)
            {
                // 답변 완료
                letters = letterRepository.findBySeniorWithAnswerStatus(
                    senior,
                    AnswerStatus.ANSWERED,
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
            Category category = categoryRepository.findByCategory(category1)
                .orElse(null);

            if(answer == 0)
            {
                // 전체글 조회 (카테고리 전체글)
                letters = letterRepository.findBySeniorLetters_SeniorAndCategory(senior, category, pageable);
            }
            else if(answer == 1)
            {
                // 답변 대기중
                letters = letterRepository.findBySeniorWithAnswerStatusAndCategory(
                    senior,
                    AnswerStatus.WAITING,
                    category,
                    pageable
                );
            }
            else if(answer == 2)
            {
                // 저장된 답변
                letters = letterRepository.findBySeniorWithAnswerStatusAndCategory(
                    senior,
                    AnswerStatus.SAVED,
                    category,
                    pageable
                );
            }
            else if(answer == 3)
            {
                // 채택 완료
                List<AnswerStatus> included = List.of(
                    AnswerStatus.ADOPTED,
                    AnswerStatus.MATCHED
                );
                letters = letterRepository.findBySeniorWithAnswerStatusInAndCategory(
                    senior,
                    included,
                    category,
                    pageable
                );
            }
            else if(answer == 4)
            {
                // 답변 완료
                letters = letterRepository.findBySeniorWithAnswerStatusAndCategory(
                    senior,
                    AnswerStatus.ANSWERED,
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
                String newKey = "letter:new:" + senior.getSeniorId() + ":" + letter.getLetterId();
                String adoptKey = "letter:isAdopt:" + senior.getSeniorId() + ":" + letter.getLetterId();
                Boolean isNew = redisTemplate.hasKey(newKey);
                Boolean isAdopt = redisTemplate.hasKey(adoptKey);
                return LetterResponseDto.from(letter, senior, isNew, isAdopt);
            })
            .toList();

        return new PageImpl<>(dtoList, letters.getPageable(), letters.getTotalElements());
    }

    // 특정 사연 조회하기
    public LetterSeniorDetailResponseDto getDetailLetterSenior(Long letterId, Long seniorId) {

        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
        JuniorDetailDto juniorDetailDto = JuniorDetailDto.from(letter.getJunior());

        // 답변 중에 특정 senior가 특정 letter에 쓴 답변 찾기
        Answer answer = answerRepository.findBySeniorAndLetter(senior, letter);

        // 사연 확인하면 new 상태 삭제
        redisTemplate.delete("letter:new:" + seniorId + ":" + letterId);
        redisTemplate.delete("letter:isAdopt:" + seniorId + ":" + letterId);

        return LetterSeniorDetailResponseDto.from(letter, answer, juniorDetailDto);
    }

    public boolean checkNew(Long seniorId) {
        // Redis에서 seniorId 관련 모든 new 사연 key 조회
        Set<String> newKeys = redisTemplate.keys("letter:new:" + seniorId + ":*");
        Set<String> adoptKeys = redisTemplate.keys("letter:isAdopt:" + seniorId + ":*");

        // key가 하나라도 있으면 true, 없으면 false
        return (newKeys != null && !newKeys.isEmpty()) || (adoptKeys != null && !adoptKeys.isEmpty());
    }
}
