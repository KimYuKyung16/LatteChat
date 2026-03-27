package com.shinhan.latte.domain.answer.service;

import com.shinhan.latte.domain.answer.dto.request.AnswerRequestDto;
import com.shinhan.latte.domain.answer.entity.Answer;
import com.shinhan.latte.domain.answer.repository.AnswerRepository;
import com.shinhan.latte.domain.chat.service.ChatRoomService;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.letter.entity.LetterStatus;
import com.shinhan.latte.domain.letter.entity.LetterType;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import com.shinhan.latte.domain.answer.entity.AnswerStatus;
import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnswerService {

    private final LetterRepository letterRepository;
    private final AnswerRepository answerRepository;
    private final ChatRoomService chatRoomService;
    private final SeniorRepository seniorRepository;
    private final RedisTemplate<String, String> redisTemplate;

    // Senior가 선택한 편지에 답변 작성
    @Transactional
    public void answerForLetter(Long seniorId, Long letterId, AnswerRequestDto requestDto) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(() -> new CustomException(ErrorCode.SENIOR_NOT_FOUND));
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        // 사연 선택한거 맞는지 확인
        boolean hasSelected = senior.getSelectedLetters().stream()
            .anyMatch(sl -> sl.getLetter().equals(letter));

        if (!hasSelected) {
            // 선택하지 않았다면 에러
            throw new CustomException(ErrorCode.LETTER_NOT_FOUND);
        }

        // 현재 답변 수 확인
        long answerCount = letter.getAnswer().stream()
            .filter(answer -> answer.getAnswerStatus() != AnswerStatus.WAITING) // WAITING 제외
            .count();

        if (answerCount >= 3) {
            senior.unselectLetter(letter); // senior 목록에서 사연 삭제
            // 해당 letter
            throw new CustomException(ErrorCode.MAX_ANSWER_LIMIT_REACHED);
        }
        // 답변 찾기
        Answer answer = answerRepository.findBySeniorAndLetter(senior, letter);

        // 답변 작성
        answer.setContent(requestDto.content());
        answer.setAnswerStatus(AnswerStatus.SAVED);
    }

    // 답변 전송
    @Transactional
    public void transmitAnswer(Long letterId, Long answerId) {
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(() -> new CustomException(ErrorCode.ANSWER_NOT_FOUND));

        // 답변을 작성한 Senior 정보
        Senior senior = answer.getSenior();
        if (senior == null) {
            throw new CustomException(ErrorCode.SENIOR_NOT_FOUND);
        }

        Junior junior = letter.getJunior();
        if (junior == null) {
            throw new CustomException(ErrorCode.JUNIOR_NOT_FOUND);
        }

        // 해당 답변이 이 편지에 속하는지 확인
        if (!answer.getLetter().getLetterId().equals(letterId)) {
            throw new CustomException(ErrorCode.ANSWER_NOT_BELONG_TO_LETTER);
        }

        // 답변 상태 확인 (이미 전송된 답변인지)
        if (answer.getAnswerStatus() == AnswerStatus.ANSWERED) {
            throw new CustomException(ErrorCode.ANSWER_ALREADY_SENT);
        }

        // 답변 전송 처리
        answer.updateStatus(AnswerStatus.ANSWERED);
        letter.updateStatus(LetterStatus.ANSWERED);

        // 답변 전송하면 letter에도 추가
        letter.addAnswer(answer);

        letter.saveAnsweredTime();
        letter.statusChangedTimeSenior();

        // 답변 전송 시 redis 상태 변화 추가
        redisTemplate.opsForValue().set("letter:isAnswer:" + letter.getJunior().getJuniorId() + ":" + letterId, "true");

        // SeniorLetter에서 답변 완료 표시 (해당 Senior가 선택한 경우)
        letter.getSeniorLetters().stream()
            .filter(sl -> sl.getSenior().equals(senior))
            .findFirst()
            .ifPresent(SeniorLetter::markAsAnswered);

    }
    // 답변 수정
    @Transactional
    public void modifyAnswer(Long letterId, Long answerId, AnswerRequestDto requestDto) {

        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(() -> new CustomException(ErrorCode.ANSWER_NOT_FOUND));

        // 해당 답변이 이 편지에 속하는지 확인
        if (!answer.getLetter().getLetterId().equals(letterId)) {
            throw new CustomException(ErrorCode.ANSWER_NOT_BELONG_TO_LETTER);
        }

        // 답변 상태 확인 - 수정 불가능한 상태들
        if (answer.getAnswerStatus() == AnswerStatus.ADOPTED ||
            answer.getAnswerStatus() == AnswerStatus.ANSWERED ||
            answer.getAnswerStatus() == AnswerStatus.MATCHED) {
            throw new CustomException(ErrorCode.CANNOT_MODIFY_ANSWER);
        }

        // 답변 내용 수정
        answer.update(requestDto.content());
        letter.statusChangedTimeSenior();
    }

    // 답변 삭제
    public void deleteAnswer(Long answerId)
    {
        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(()->new CustomException(ErrorCode.ANSWER_NOT_FOUND));

//        Letter letter = answer.getLetter();
//        if (letter != null) {
//            letter.getAnswer().remove(answer);
//            answer.unlinkLetter();
//        }
//
//        Senior senior = answer.getSenior();
//        if (senior != null) {
//            senior.getAnswers().remove(answer);
//            answer.unlinkSenior();
//        }
//
//        answerRepository.delete(answer);
        answer.setAnswerStatus(AnswerStatus.WAITING);
        answer.setContent(null);
    }
    // 답변 채택
    @Transactional
    public void adoptAnswer(Long letterId, Long answerId) {
        // Letter 조회
        Letter letter = letterRepository.findById(letterId)
            .orElseThrow(() -> new CustomException(ErrorCode.LETTER_NOT_FOUND));

        // Answer 조회
        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(() -> new CustomException(ErrorCode.ANSWER_NOT_FOUND));

        Senior senior = answer.getSenior();
        Junior junior = letter.getJunior();

        // 예외 처리
        if(senior == null) { throw new CustomException(ErrorCode.SENIOR_NOT_FOUND); }
        if(junior == null){throw new CustomException(ErrorCode.JUNIOR_NOT_FOUND);}
        if(answer.getAnswerStatus() == AnswerStatus.ADOPTED) { throw new CustomException(ErrorCode.SENIOR_ALREADY_ADOPTED);}

        // 해당 답변이 이 편지에 속하는지 확인
        if (!answer.getLetter().getLetterId().equals(letterId)) {
            throw new CustomException(ErrorCode.ANSWER_NOT_BELONG_TO_LETTER);
        }

        // 커피콩 지급
        if(letter.getLetterType() == LetterType.NORMAL)
        {
            //normal
            senior.addPoint(300);
        }
        else if(letter.getLetterType() == LetterType.BONUS) {
            //bonus
            senior.addPoint(500);
        }

        // 상태 변경 및 채택수 증가
        senior.increaseAdopt();
        letter.updateStatus(LetterStatus.ADOPTED);
        answer.updateStatus(AnswerStatus.ADOPTED);

        // redis 상태 변화 new
        redisTemplate.opsForValue().set("letter:isAdopt:" + senior.getSeniorId() + ":" + letterId, "true");

        // 채팅룸 생성 (이미 있다면 pass)
        chatRoomService.createChatRoom(senior, junior);

        // SeniorLetter에서 해당 Senior의 답변 완료 처리
        letter.getSeniorLetters().stream()
            .filter(sl -> sl.getSenior().equals(senior))
            .findFirst()
            .ifPresent(SeniorLetter::markAsAnswered);
    }
}
