package com.shinhan.latte.domain.workExperience.service;

import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.senior.repository.SeniorRepository;
import com.shinhan.latte.domain.workExperience.dto.request.WorkExperienceRequestDto;
import com.shinhan.latte.domain.workExperience.entity.WorkExperience;
import com.shinhan.latte.domain.workExperience.repository.WorkExperienceRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkExperienceService {

    private final SeniorRepository seniorRepository;
    private final WorkExperienceRepository workExperienceRepository;

    public void saveSeniorExperience(Long seniorId, WorkExperienceRequestDto requestDto) {
        Senior senior = seniorRepository.findById(seniorId)
            .orElseThrow(()-> new CustomException(ErrorCode.SENIOR_NOT_FOUND));

        WorkExperience workExperience = WorkExperience.builder()
            .senior(senior)
            .name(requestDto.name())
            .workPeriod(requestDto.workPeriod())
            .company(requestDto.company())
            .job(requestDto.job())
            .build();

        workExperienceRepository.save(workExperience);
        senior.getWorkExperiences().add(workExperience);

    }
}
