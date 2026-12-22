package io.swkoreatech.kosp.domain.terms.dto.response;

import io.swkoreatech.kosp.common.terms.model.Terms;
import io.swkoreatech.kosp.common.terms.model.TermsType;

/**
 * 약관 응답 DTO.
 *
 * <p>{@code type}, {@code title} 은 약관 2종(이용약관·개인정보 수집·이용 동의) 도입 때 추가했다.
 * 기존 필드(id, version, content)는 그대로 두어 이전 프론트엔드도 계속 동작한다.</p>
 *
 * @param id      약관 ID
 * @param type    약관 종류
 * @param version 약관 버전
 * @param title   화면에 표시할 약관 제목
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
            terms.getId(),
            terms.getType(),
            terms.getVersion(),
            terms.getType().getDescription(),
            terms.getContent()
        );
    }
}
