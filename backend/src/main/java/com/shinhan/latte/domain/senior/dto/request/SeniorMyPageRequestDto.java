package com.shinhan.latte.domain.senior.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;
import org.springframework.web.multipart.MultipartFile;

@Builder
public record SeniorMyPageRequestDto(

    List<String> tag,

    @Size(max = 50, message = "이름은 최대 50자까지 가능합니다.")
    String name,

    @Size(max = 100, message = "소개는 최대 100자까지 가능합니다.")
    String introduce,

    @Schema(type = "string", format = "binary", nullable = true) MultipartFile image
) {
}
