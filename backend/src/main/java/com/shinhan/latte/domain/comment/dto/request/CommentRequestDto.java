package com.shinhan.latte.domain.comment.dto.request;

import com.shinhan.latte.domain.member.entity.MemberType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CommentRequestDto(

    MemberType memberType,
    Long seniorId,
    Long juniorId,
    Long parentId,

    @NotBlank(message = "댓글 내용을 입력해주세요.")
    @Size(max = 500, message = "댓글은 최대 100자까지 가능합니다.")
    String comment

) {

}
