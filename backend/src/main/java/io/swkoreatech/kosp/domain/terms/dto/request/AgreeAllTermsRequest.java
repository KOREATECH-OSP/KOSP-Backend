package io.swkoreatech.kosp.domain.terms.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 약관 일괄 동의 요청 DTO.
 *
 * @param termsIds 동의할 약관 ID 목록. 현재 유효한 약관 전체를 포함해야 한다.
 */
public record AgreeAllTermsRequest(

    @Schema(description = "동의할 약관 ID 목록 (현재 유효한 약관 전체)", example = "[1, 2]")
    @NotEmpty(message = "약관 ID 목록은 필수입니다.")
    List<@NotNull Long> termsIds
) {
}
