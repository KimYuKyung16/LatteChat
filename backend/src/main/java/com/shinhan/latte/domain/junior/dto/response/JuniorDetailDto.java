package com.shinhan.latte.domain.junior.dto.response;

import com.shinhan.latte.domain.member.entity.AgeType;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.tag.entity.JuniorTag;
import java.util.List;
import lombok.Builder;

@Builder
public record JuniorDetailDto(
    Long juniorId,
    String name,
    String image,
    List<String> tag,
    String introduce,
    AgeType age
) {
    public static JuniorDetailDto from(Junior junior)
    {
        List<String> tags = junior.getTags().stream()
            .map(JuniorTag::getName)
            .toList();

        return JuniorDetailDto.builder()
            .juniorId(junior.getJuniorId())
            .name(junior.getName())
            .image(junior.getImage())
            .introduce(junior.getIntroduce())
            .tag(tags)
            .age(junior.getAge())
            .build();
    }
}
