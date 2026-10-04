package io.swkoreatech.kosp.domain.terms.dto.response;

import java.util.List;

import io.swkoreatech.kosp.common.terms.model.Terms;

/**
 * 현재 유효한 약관 목록 응답 DTO.
 *
 * @param terms 활성 약관 목록 (활성 약관이 없으면 빈 목록)
 */
public record TermsListResponse(
    List<TermsResponse> terms
) {
    public static TermsListResponse from(List<Terms> terms) {
        return new TermsListResponse(terms.stream().map(TermsResponse::from).toList());
    }
}
