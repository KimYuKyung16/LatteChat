package com.shinhan.latte.domain.senior.dto.response;

import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.tag.entity.SeniorTag;
import java.util.List;
import lombok.Builder;

@Builder
public record SeniorDetailDto(
    Long seniorId,
    String name,
    String image,
    List<String> tag,
    String introduce,
    int adopt,
    AgeType age

) {
    public static SeniorDetailDto from(Senior senior)
    {
        List<String> tags = senior.getTags().stream()
            .map(SeniorTag::getName)
            .toList();
        return SeniorDetailDto.builder()
            .seniorId(senior.getSeniorId())
            .name(senior.getName())
            .introduce(senior.getIntroduce())
            .adopt(senior.getAdopt())
            .image(senior.getImage())
            .tag(tags)
            .age(senior.getAge())
            .build();
    }
}
