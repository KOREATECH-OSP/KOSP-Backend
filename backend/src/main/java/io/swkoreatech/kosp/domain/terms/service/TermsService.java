package io.swkoreatech.kosp.domain.terms.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.common.exception.ExceptionMessage;
import io.swkoreatech.kosp.common.exception.GlobalException;
import io.swkoreatech.kosp.common.terms.model.Terms;
import io.swkoreatech.kosp.common.terms.model.UserTermsAgreement;
import io.swkoreatech.kosp.common.terms.repository.TermsRepository;
import io.swkoreatech.kosp.common.terms.repository.UserTermsAgreementRepository;
import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.common.user.repository.UserRepository;
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsListResponse;
import lombok.RequiredArgsConstructor;

/**
 * 약관 서비스.
 * <p>약관 조회, 사용자 동의 저장, 미동의 여부 판단을 처리한다.
 * 현재 유효한 약관(종류별 활성 버전) 전체에 동의해야 동의 완료로 본다.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TermsService {

    private final TermsRepository termsRepository;
    private final UserTermsAgreementRepository userTermsAgreementRepository;
    private final UserRepository userRepository;

    /**
     * 현재 유효한 약관 목록을 조회한다.
     *
     * @return 활성 약관 목록 (없으면 빈 목록)
     */
    public TermsListResponse getActiveTerms() {
        return TermsListResponse.from(termsRepository.findAllByIsActiveTrueOrderByIdAsc());
    }

    /**
     * 현재 유효한 약관 전체에 대한 사용자 동의를 저장한다.
     * 이미 동의한 약관은 다시 저장하지 않는다.
     *
     * @param userId  사용자 ID
     * @param request 동의 요청 (약관 ID 목록)
     * @throws GlobalException 활성 약관이 누락되었거나 유효하지 않은 약관이 포함된 경우
     */
    @Transactional
    public void agreeTerms(Long userId, AgreeTermsRequest request) {
        User user = userRepository.getById(userId);
        saveAgreements(user, getTermsToAgree(request.termsIds()));
    }

    /**
     * 요청한 약관 ID 목록이 현재 유효한 약관과 정확히 일치하는지 검증하고, 동의 대상 약관을 반환한다.
     * 활성 약관이 없으면 빈 목록을 반환한다.
     *
     * @param termsIds 동의할 약관 ID 목록
     * @return 동의 대상 활성 약관 목록
     * @throws GlobalException 활성 약관이 누락되었거나 유효하지 않은 약관이 포함된 경우
     */
    public List<Terms> getTermsToAgree(Collection<Long> termsIds) {
        List<Terms> activeTerms = termsRepository.findAllByIsActiveTrueOrderByIdAsc();
        Set<Long> activeIds = activeTerms.stream().map(Terms::getId).collect(Collectors.toSet());
        Set<Long> requestedIds = Set.copyOf(termsIds);

        if (!activeIds.containsAll(requestedIds)) {
            throw new GlobalException(ExceptionMessage.TERMS_NOT_ACTIVE);
        }
        if (!requestedIds.containsAll(activeIds)) {
            throw new GlobalException(ExceptionMessage.TERMS_AGREEMENT_INCOMPLETE);
        }
        return activeTerms;
    }

    /**
     * 사용자의 약관 동의를 저장한다. 이미 동의한 약관은 건너뛴다.
     *
     * @param user  대상 사용자
     * @param terms 동의할 약관 목록 ({@link #getTermsToAgree}로 검증된 목록)
     */
    @Transactional
    public void saveAgreements(User user, List<Terms> terms) {
        LocalDateTime now = LocalDateTime.now();
        terms.stream()
            .filter(t -> !userTermsAgreementRepository.existsByUserAndTerms(user, t))
            .forEach(t -> userTermsAgreementRepository.save(UserTermsAgreement.builder()
                .user(user)
                .terms(t)
                .agreedAt(now)
                .build()));
    }

    /**
     * 사용자가 현재 유효한 약관 전체에 동의했는지 여부를 판단한다.
     * 관리자 페이지 접근 권한을 가진 역할({@code Role.canAccessAdmin})의 보유자는 면제한다.
     *
     * @param user 대상 사용자
     * @return 동의가 필요하면 {@code true}
     */
    public boolean needsTermsAgreement(User user) {
        if (isAdmin(user)) {
            return false;
        }

        List<Terms> activeTerms = termsRepository.findAllByIsActiveTrueOrderByIdAsc();
        if (activeTerms.isEmpty()) {
            // 활성 약관이 없으면 동의 불필요 (서비스 중단 방지)
            return false;
        }
        return userTermsAgreementRepository.countByUserAndTermsIn(user, activeTerms) < activeTerms.size();
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream()
            .anyMatch(role -> Boolean.TRUE.equals(role.getCanAccessAdmin()));
    }
}
