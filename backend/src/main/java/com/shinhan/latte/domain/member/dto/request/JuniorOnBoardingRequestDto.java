package com.shinhan.latte.domain.member.dto.request;

import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.member.entity.MemberType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import org.hibernate.validator.constraints.Length;

@Data
public class JuniorOnBoardingRequestDto {

    @NotBlank(message = "이름(닉네임)은 필수입니다.")
    private String name;

    @NotNull(message = "역할은 필수입니다.")
    private MemberType memberType;

    @NotNull(message = "나이는 필수입니다.")
    private AgeType age;

    @Length(max = 100, message = "소개는 최대 100자까지 입력 가능합니다.")
    private String introduce;

    private boolean pushAllowed;
}
