package io.swkoreatech.kosp.domain.terms.dto.response;

import io.swkoreatech.kosp.common.terms.model.Terms;
import io.swkoreatech.kosp.common.terms.model.TermsType;

/**
 * 약관 응답 DTO.
 *
 * @param id      약관 ID
 * @param type    약관 종류
 * @param version 약관 버전
 * @param title   약관 제목
 * @param content 약관 내용
 */
public record TermsResponse(
    Long id,
    TermsType type,
    String version,
    String title,
    String content
) {
    public static TermsResponse from(Terms terms) {
        return new TermsResponse(
            terms.getId(), terms.getType(), terms.getVersion(), terms.getTitle(), terms.getContent());
    }
}
