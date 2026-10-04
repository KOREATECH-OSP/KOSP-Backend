package io.swkoreatech.kosp.domain.terms.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsListResponse;
import io.swkoreatech.kosp.global.security.annotation.AuthUser;
import jakarta.validation.Valid;

/**
 * 이용약관 API 인터페이스.
 */
@Tag(name = "Terms", description = "이용약관 API")
@RequestMapping("/v1/terms")
public interface TermsApi {

    @Operation(summary = "현재 약관 목록 조회", description = "현재 유효한 약관(종류별 활성 버전) 목록을 조회합니다. 활성 약관이 없으면 빈 목록을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    ResponseEntity<TermsListResponse> getActiveTerms();

    @Operation(summary = "약관 동의", description = "현재 유효한 약관 전체에 동의합니다. 이미 동의한 약관은 다시 저장하지 않습니다.")
    @ApiResponse(responseCode = "200", description = "동의 성공")
    @ApiResponse(responseCode = "400", description = "활성 약관 누락 또는 유효하지 않은 약관 포함")
    @ApiResponse(responseCode = "401", description = "인증 필요")
    @PostMapping("/agree")
    ResponseEntity<Void> agreeTerms(@AuthUser User user, @Valid @RequestBody AgreeTermsRequest request);
}
