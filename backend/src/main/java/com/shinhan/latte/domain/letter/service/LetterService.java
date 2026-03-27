package com.shinhan.latte.domain.letter.service;

import com.shinhan.latte.domain.answer.dto.response.AnswerResponseDto;
import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.repository.AnswerRepository;
import com.shinhan.latte.domain.answer.service.AnswerService;
import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.Keyword;
import com.shinhan.latte.domain.category.repository.CategoryRepository;
import com.shinhan.latte.domain.category.service.CategoryService;
import com.shinhan.latte.domain.chat.service.ChatRoomService;
import com.shinhan.latte.domain.comment.dto.response.CommentResponseDto;
import com.shinhan.latte.domain.comment.entity.Comment;
import com.shinhan.latte.domain.comment.service.CommentService;
import com.shinhan.latte.domain.image.dto.response.OpenAiImageResponseDto;
import com.shinhan.latte.domain.image.service.ImageService;
import com.shinhan.latte.domain.image.service.S3Uploader;
import com.shinhan.latte.domain.junior.dto.response.JuniorDetailDto;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.letter.dto.request.LetterRequestDto;
import com.shinhan.latte.domain.letter.dto.response.LetterAllResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterDetailResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterMainResponseDto;
import com.shinhan.latte.domain.letter.dto.response.LetterResponseDto;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.dto.response.LetterSeniorDetailResponseDto;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.entity.Like;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.letter.repository.LikeRepository;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.dto.response.SeniorDetailDto;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
public class LetterService {

    private final JuniorRepository juniorRepository;
    private final LetterRepository letterRepository;
    private final CategoryService categoryService;
    private final SeniorRepository seniorRepository;
    private final CategoryRepository categoryRepository;
    private final S3Uploader s3Uploader;
    private final CommentService commentService;
    private final LikeRepository likeRepository;
    private final ChatRoomService chatRoomService;
    private final ImageService imageService;
    private final AnswerRepository answerRepository;
    private final RedisTemplate<String, String> redisTemplate;

    // 사연 작성
    public void saveLetter(Long juniorId, LetterRequestDto requestDto) {

        Junior junior = juniorRepository.findById(juniorId)
            .orElseThrow(()->new CustomException(ErrorCode.JUNIOR_NOT_FOUND));

        Letter letter = Letter.builder()
            .title(requestDto.title())
            .content(requestDto.content())
            .letterStatus(LetterStatus.WRITING)
            .isOpen(requestDto.isOpen())
            .letterType(LetterType.NORMAL)
            .answerType(requestDto.answerType())
            .createTime(LocalDateTime.now()) // 생성 시점 저장
            .build();

        junior.addLetter(letter); // 양방향 연관관계
        categoryService.saveCategory(letter, requestDto.category());

        letterRepository.save(letter);

    }

    // 사연 수정
    @Transactional
    public void updateLetter(Long letterId, LetterRequestDto requestDto) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));
        Category category;
        if(requestDto.category() != null) {
            category = categoryRepository.findByCategory(requestDto.category())
                .orElseGet(() -> {
                    // 없으면 새로 생성
                    categoryService.saveCategory(letter, requestDto.category());
                    return categoryRepository.findByCategory(requestDto.category())
                        .orElseThrow();
                });
        }
        else {
            category = null;
        }
        letter.update(category, requestDto.title(), requestDto.content(), requestDto.isOpen(), requestDto.answerType());
        letter.statusChangedTimeJunior();
    }

    // 사연 전송 전 이미지 생성
    @Transactional
    public String generateLetterImage(Long letterId) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        OpenAiImageResponseDto response = imageService.generate(letter.getContent(), "1024x1024");

        if (response == null || response.data() == null || response.data().isEmpty() || response.data().get(0).b64_json() == null) {
            throw new CustomException(ErrorCode.FAIL_IMAGE_GENERATION);
        }

        String base64 = response.data().get(0).b64_json();
        String url = s3Uploader.uploadBase64Png(base64, "dalle3");

//      이미지 저장
        letter.saveImage(url);
        return url;
    }

    @Transactional
    public void sendLetter(Long letterId)
    {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        // 이미 보낸 사연일때
        if(letter.getLetterStatus() != LetterStatus.WRITING) { throw new CustomException(ErrorCode.LETTER_CANNOT_MODIFY); }

        letter.updateStatus(LetterStatus.SENT);
        letter.statusChangedTimeJunior();
        letter.saveSendTime(); // 사연 보낸 시점으로 24시간 후에 목록에서 사라짐
    }

    // 사연 삭제
    public void deleteLetter(Long letterId)
    {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        // 연관 관계 끊기
        for (Answer answer : letter.getAnswer()) {
            answer.unlinkLetter();
        }
        letter.getAnswer().clear();  // Letter의 answer 리스트를 비움

        // 이미지 s3에서 삭제하기
        s3Uploader.deleteImage(letter.getImage());

        letterRepository.deleteById(letterId);
    }

    // 중장년층 letter 탐색하기 (스와이프하면서)
    public Page<LetterResponseDto> getRandomLetter(int page, Long seniorId) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.ASC, "answerCount")
            .and(Sort.by(Sort.Direction.DESC, "createdAt")));

        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        // 시니어 카테고리 모음
        Set<Keyword> categories = senior.getSeniorCategories().stream()
            .map(sc -> sc.getCategory().getCategory())
            .collect(Collectors.toSet());

        if (categories.isEmpty()) {
            throw new CustomException(ErrorCode.CATEGORY_NOT_FOUND);
        }

        // SENT, ANSWERED인 사연들

        List<LetterStatus> included = List.of(
            LetterStatus.ANSWERED,
            LetterStatus.SENT
        );
        Page<Letter> letters = letterRepository.findByCategory_CategoryInAndLetterStatusIn(
            categories, included, pageable);

        if (letters.isEmpty()) {
            return Page.empty(pageable);
        }

        // 이미 선택한 사연 제외
        Set<Long> selectedLetterIds = senior.getSelectedLetterList().stream()
            .map(Letter::getLetterId)
            .collect(Collectors.toSet());

        List<Letter> filtered = letters.stream()
            // 이미 선택한 사연 제외
            .filter(l -> !selectedLetterIds.contains(l.getLetterId()))
            // 답변 3개 이상인 사연 제외 (WAITING 제외)
            .filter(l -> l.getAnswer().stream()
                .filter(a -> a.getAnswerStatus() != AnswerStatus.WAITING) // WAITING 제외
                .count() < 3
            )
            .toList();

        return new PageImpl<>(
            filtered,
            pageable,
            letters.getTotalElements()
        ).map(LetterResponseDto::from);
    }

    // 중장년층 사연 선택하기
    @Transactional
    public void getLetter(Long seniorId, Long letterId) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        // 선택한 편지가 5개 이상인지 확인
        long notAnsweredCount = senior.getSelectedLetters().stream()
            .filter(sl -> !sl.isAnswered())
            .count();

        if (notAnsweredCount >= 5) {
            throw new CustomException(ErrorCode.MAX_LETTER_LIMIT_EXCEEDED);
        }
        Answer answer = Answer.builder()
            .letter(letter)
            .senior(senior)
            .content("")
            .receiveTime(LocalDateTime.now())
            .answerStatus(AnswerStatus.WAITING)
            .build();

        // redis에 상태 new 저장
        redisTemplate.opsForValue().set("letter:new:" + seniorId + ":" + letterId, "true");

        senior.selectLetter(letter);

        answerRepository.save(answer);
    }



    @Transactional
    // 게시물로 올라온 사연 조회하기 (All)
    public LetterAllResponseDto getLetterInPost(Long letterId, Long userId, MemberType memberType) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(()-> new CustomException(ErrorCode.LETTER_NOT_FOUND));
        JuniorDetailDto juniorDetailDto = JuniorDetailDto.from(letter.getJunior());

        AnswerResponseDto answerResponseDto = letter.getAnswer().stream()
            .filter(answer -> answer.getAnswerStatus() == AnswerStatus.ADOPTED)
            .findFirst()
            .map(answer -> {
                SeniorDetailDto seniorDetailDto = SeniorDetailDto.from(answer.getSenior());
                return AnswerResponseDto.from(answer, seniorDetailDto);
            })
            .orElse(null);


        letter.increaseView();
        long totalComments = countAllComments(letter.getComments());

        String key = "letter:like:" + letter.getLetterId() + ":" + userId + ":" + memberType;
        boolean liked = redisTemplate.hasKey(key);
        return LetterAllResponseDto.from(letter, totalComments, juniorDetailDto, answerResponseDto, liked);
    }

    public long countAllComments(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) return 0;

        return comments.stream()
            .filter(comment -> comment.getParent() == null) // 최상위 댓글만
            .mapToLong(comment -> 1 + countAllComments(comment.getChildren()))
            .sum();
    }

    @Transactional
    public void toggleHeart(Long letterId, Long userId, MemberType memberType) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        String key = "letter:like:" + letterId + ":" + userId + ":" + memberType;
        if (redisTemplate.hasKey(key)) {
            redisTemplate.delete(key); // 좋아요 취소
            letter.decreaseHeart();
        } else {
            redisTemplate.opsForValue().set(key, "true"); // 좋아요 추가
            letter.increaseHeart();
        }
    }


    // 카테고리 별 사연 조회 (커뮤니티 목록)
    public Page<LetterMainResponseDto> getCategoryLetterList(int page, String filter, Keyword category1, Long userId, MemberType memberType) {

        Pageable pageable = null;
        if(Objects.equals(filter, "all"))
        {
            pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        else if(Objects.equals(filter, "view"))
        {
            pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "view"));
        }
        else
        {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        List<LetterStatus> included = List.of(
            LetterStatus.ADOPTED,
            LetterStatus.MATCHED
        );

        Page<Letter> letters = null;

        if (category1 == null) {
            letters = letterRepository.findByLetterStatusInAndIsOpen(included, true, pageable);
        } else {
            Category category = categoryRepository.findByCategory(category1)
                .orElse(null);
            letters = letterRepository.findByCategoryAndLetterStatusInAndIsOpen(category, included, true, pageable);
        }

        return letters.map(letter -> {
            String key = "letter:like:" + letter.getLetterId() + ":" + userId + ":" + memberType;
            boolean liked = redisTemplate.hasKey(key);
            long totalComments = countAllComments(letter.getComments());
            return LetterMainResponseDto.from(letter, liked, totalComments);
        });
    }

    // 라떼 보관함에서 최신 5개 가져오기(for junior)
    public List<LetterResponseDto> getRecentFiveLettersForJunior(Long juniorId) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        Pageable pageable = PageRequest.of(0, 5);

        List<Letter> letters = letterRepository.findTop5ByJuniorIdExcludingExpiredAnswers(
            juniorId, cutoffTime, pageable
        );

        return letters.stream()
            .map(LetterResponseDto::from)
            .toList();
    }

    public Long countLetter(Long seniorId) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(()->new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        return senior.getSelectedLetters().stream()
            .filter(sl -> !sl.isAnswered())
            .count();
    }

}
