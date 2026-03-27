package com.shinhan.latte.domain.member.dto.request;

import com.shinhan.latte.domain.category.dto.CategoryDto;
import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.member.entity.MemberType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class SeniorOnBoardingRequestDto {

    @NotBlank(message = "이름(닉네임)은 필수입니다.")
    private String name;

    @NotNull(message = "나이는 필수입니다.")
    private AgeType age;

    @NotNull(message = "역할은 필수입니다.")
    private MemberType memberType;

    @Length(max = 100, message = "소개는 최대 100자까지 입력 가능합니다.")
    private String introduce;

    @Size(min = 1, message = "선호도는 한 개 이상 선택해야 합니다.")
    private List<CategoryDto> categoryList;

    private boolean pushAllowed;
}
