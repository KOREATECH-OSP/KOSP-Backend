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
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeAllTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsListResponse;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsResponse;
import io.swkoreatech.kosp.global.security.annotation.AuthUser;
import jakarta.validation.Valid;

/**
 * 이용약관 API 인터페이스.
 */
@Tag(name = "Terms", description = "이용약관 API")
@RequestMapping("/v1/terms")
public interface TermsApi {

    @Operation(summary = "현재 이용약관 조회", description = "현재 유효한 이용약관(SERVICE)을 조회합니다. 약관 전체는 /v1/terms/active 를 사용하세요.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "404", description = "활성 약관 없음")
    @GetMapping
    ResponseEntity<TermsResponse> getActiveTerms();

    @Operation(summary = "이용약관 동의", description = "지정한 버전의 이용약관(SERVICE)에 동의합니다. 이미 동의한 경우 무시됩니다. 약관 전체 동의는 /v1/terms/agree-all 을 사용하세요.")
    @ApiResponse(responseCode = "200", description = "동의 성공")
    @ApiResponse(responseCode = "401", description = "인증 필요")
    @ApiResponse(responseCode = "404", description = "약관 버전 없음")
    @PostMapping("/agree")
    ResponseEntity<Void> agreeTerms(@AuthUser User user, @Valid @RequestBody AgreeTermsRequest request);

    @Operation(summary = "현재 약관 목록 조회", description = "현재 유효한 약관 전체(이용약관, 개인정보 수집·이용 동의)를 조회합니다. 활성 약관이 없으면 빈 목록입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/active")
    ResponseEntity<TermsListResponse> getActiveTermsList();

    @Operation(summary = "약관 일괄 동의", description = "현재 유효한 약관 전체에 한 번에 동의합니다. 유효한 약관 ID 를 빠짐없이 보내야 합니다. 이미 동의한 약관은 무시됩니다.")
    @ApiResponse(responseCode = "200", description = "동의 성공")
    @ApiResponse(responseCode = "400", description = "유효한 약관 누락, 또는 유효하지 않은 약관 포함")
    @ApiResponse(responseCode = "401", description = "인증 필요")
    @PostMapping("/agree-all")
    ResponseEntity<Void> agreeAllTerms(@AuthUser User user, @Valid @RequestBody AgreeAllTermsRequest request);
}
