package com.shinhan.latte.domain.member.service;

import com.shinhan.latte.domain.category.entity.Category;
import com.shinhan.latte.domain.category.entity.SeniorCategory;
import com.shinhan.latte.domain.category.repository.CategoryRepository;
import com.shinhan.latte.domain.category.repository.SeniorCategoryRepository;
import com.shinhan.latte.domain.category.service.CategoryService;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.junior.repository.JuniorRepository;
import com.shinhan.latte.domain.member.dto.InterestDto;
import com.shinhan.latte.domain.member.dto.request.JuniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.dto.request.SeniorOnBoardingRequestDto;
import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.member.repository.MemberRepository;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class MemberOnboardingService {

    private final MemberRepository memberRepository;
    private final SeniorRepository seniorRepository;
    private final JuniorRepository juniorRepository;
    private final CategoryService categoryService;

    // 중장년층 정보 수집 저장
    public Long saveSeniorOnboarding(Long memberId, SeniorOnBoardingRequestDto requestDto) {

        // 멤버 역할 저장
        Member member = memberRepository.findById(memberId)
            .orElseThrow(()-> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        // if memberType!=null 에러던지기
        if(member.getMemberType() != null)
        {
            throw new CustomException(ErrorCode.SENIOR_ALREADY_EXIST);
        }

        member.updateMemberType(MemberType.SENIOR);

        // 기본 정보 저장
        Senior senior = Senior.builder()
                .member(member)
                .name(requestDto.getName())
                .introduce(requestDto.getIntroduce())
                .age(requestDto.getAge())
                .build();

        seniorRepository.save(senior);

        // 카테고리 등록
        if (requestDto.getCategoryList() != null && !requestDto.getCategoryList().isEmpty())
        {
            // 리스트에서 하나씩 뽑아서 저장
            requestDto.getCategoryList().forEach(categoryDto ->
                categoryService.createCategory(senior, categoryDto));
        }

         return senior.getSeniorId();
    }

    // 청년층 정보 수집 저장
    public void saveJuniorOnboarding(Long memberId, JuniorOnBoardingRequestDto requestDto) {
        // 멤버 역할 저장
        Member member = memberRepository.findById(memberId)
            .orElseThrow(()-> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        // if memberType!=null 에러던지기
        if(member.getMemberType() != null)
        {
            throw new CustomException(ErrorCode.JUNIOR_ALREADY_EXIST);
        }

        member.updateMemberType(MemberType.JUNIOR);

        Junior junior = Junior.builder()
                .member(member)
                .name(requestDto.getName())
                .age(requestDto.getAge())
                .introduce(requestDto.getIntroduce())
                .build();
        juniorRepository.save(junior);
    }

    // 이벤트성 푸시 알림 동의 여부 업데이트 (DB 저장 X)
    public void updatePushAllowed(Long memberId, boolean isAllowed) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        member.updatePushAllowed(isAllowed);
    }

}


