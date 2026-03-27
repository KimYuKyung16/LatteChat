package com.shinhan.latte.domain.member.dto.response;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.entity.Senior;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponseDto {
//    private Long memberId;
    private MemberType memberType;
    private Long juniorId;
    private Long seniorId;
}