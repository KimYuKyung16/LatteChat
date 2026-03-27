package com.shinhan.latte.domain.senior.dto.response;

import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.senior.entity.Senior;
import lombok.Builder;

@Builder
public record SeniorProfileDto(
    Long seniorId,
    String image,
    String name,
    AgeType age
) {
    public static SeniorProfileDto from(Senior senior)
    {
        return SeniorProfileDto.builder()
            .seniorId(senior.getSeniorId())
            .image(senior.getImage())
            .name(senior.getName())
            .age(senior.getAge())
            .build();
    }
}
