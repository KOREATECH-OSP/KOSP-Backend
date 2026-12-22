package io.swkoreatech.kosp.domain.terms.dto.response;

import java.util.Comparator;
import java.util.List;

import io.swkoreatech.kosp.common.terms.model.Terms;

/**
 * 현재 유효한 약관 목록 응답 DTO.
 *
 * <p>약관 종류 순서(이용약관 → 개인정보 수집·이용 동의)로 정렬한다.</p>
 *
 * @param terms 현재 유효한 약관 목록
 */
public record TermsListResponse(
    List<TermsResponse> terms
) {
    public static TermsListResponse from(List<Terms> terms) {
        return new TermsListResponse(terms.stream()
            .sorted(Comparator.comparing(Terms::getType))
            .map(TermsResponse::from)
            .toList());
    }
}
