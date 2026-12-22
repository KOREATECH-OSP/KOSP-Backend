package io.swkoreatech.kosp.domain.terms.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.common.exception.ExceptionMessage;
import io.swkoreatech.kosp.common.exception.GlobalException;
import io.swkoreatech.kosp.common.terms.model.Terms;
import io.swkoreatech.kosp.common.terms.model.TermsType;
import io.swkoreatech.kosp.common.terms.model.UserTermsAgreement;
import io.swkoreatech.kosp.common.terms.repository.TermsRepository;
import io.swkoreatech.kosp.common.terms.repository.UserTermsAgreementRepository;
import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.common.user.repository.UserRepository;
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeAllTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.request.AgreeTermsRequest;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsListResponse;
import io.swkoreatech.kosp.domain.terms.dto.response.TermsResponse;
import lombok.RequiredArgsConstructor;

/**
 * 약관 서비스.
 * <p>약관 조회, 사용자 동의 저장, 미동의 여부 판단을 처리한다.</p>
 *
 * <p>버전 문자열로 약관을 찾는 기존 경로({@link #agreeTerms}, {@link #agreeTermsIfProvided})는
 * 이용약관(SERVICE)만 다루던 시절의 API 이므로 SERVICE 안에서만 찾는다. 개인정보 수집·이용 동의(PRIVACY)도
 * 버전 {@code 1.0} 을 쓰기 때문에, 종류를 가리지 않고 찾으면 두 약관이 함께 걸려 기존 프론트의 동의가 실패한다.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TermsService {

    private final TermsRepository termsRepository;
    private final UserTermsAgreementRepository userTermsAgreementRepository;
    private final UserRepository userRepository;

    /**
     * 현재 유효한 서비스 이용약관(SERVICE)을 조회한다.
     *
     * @return 현재 약관 응답
     */
    public TermsResponse getActiveTerms() {
        Terms terms = termsRepository.getActive();
        return TermsResponse.from(terms);
    }

    /**
     * 현재 유효한 약관 전체(종류별 1개씩)를 조회한다.
     *
     * @return 활성 약관 목록. 활성 약관이 없으면 빈 목록
     */
    public TermsListResponse getActiveTermsList() {
        return TermsListResponse.from(termsRepository.findAllByIsActiveTrue());
    }

    /**
     * 사용자가 지정한 버전의 이용약관(SERVICE)에 동의를 저장한다.
     * 이미 동의한 경우 멱등하게 처리한다 (중복 저장 없음).
     *
     * @param userId  사용자 ID
     * @param request 동의 요청 (이용약관 버전 포함)
     * @throws GlobalException 해당 버전의 이용약관이 없는 경우
     */
    @Transactional
    public void agreeTerms(Long userId, AgreeTermsRequest request) {
        User user = userRepository.getById(userId);
        Terms terms = termsRepository.findByTypeAndVersion(TermsType.SERVICE, request.version())
            .orElseThrow(() -> new GlobalException(ExceptionMessage.TERMS_VERSION_NOT_FOUND));
        saveAgreement(user, terms);
    }

    /**
     * 현재 유효한 약관 전체에 한 번에 동의를 저장한다.
     * 이미 동의한 약관은 건너뛴다 (멱등).
     *
     * @param userId  사용자 ID
     * @param request 동의할 약관 ID 목록
     * @throws GlobalException 유효하지 않은 약관 ID 가 섞여 있거나({@code TERMS_NOT_ACTIVE}),
     *                         유효한 약관 중 빠진 것이 있는 경우({@code TERMS_AGREEMENT_INCOMPLETE})
     */
    @Transactional
    public void agreeAllTerms(Long userId, AgreeAllTermsRequest request) {
        User user = userRepository.getById(userId);
        List<Terms> activeTerms = termsRepository.findAllByIsActiveTrue();

        Set<Long> activeIds = new HashSet<>();
        activeTerms.forEach(terms -> activeIds.add(terms.getId()));
        Set<Long> requestedIds = new HashSet<>(request.termsIds());

        if (!activeIds.containsAll(requestedIds)) {
            throw new GlobalException(ExceptionMessage.TERMS_NOT_ACTIVE);
        }
        if (!requestedIds.containsAll(activeIds)) {
            throw new GlobalException(ExceptionMessage.TERMS_AGREEMENT_INCOMPLETE);
        }
        activeTerms.forEach(terms -> saveAgreement(user, terms));
    }

    /**
     * 사용자가 현재 활성화된 약관(종류별 1개씩) 중 하나라도 동의하지 않았는지 판단한다.
     * 활성 약관이 하나도 없으면 동의가 필요 없다.
     *
     * @param user 대상 사용자
     * @return 미동의 약관이 하나라도 있으면 {@code true}
     */
    public boolean needsTermsAgreement(User user) {
        return termsRepository.findAllByIsActiveTrue().stream()
            .anyMatch(terms -> !userTermsAgreementRepository.existsByUserAndTerms(user, terms));
    }

    /**
     * 회원가입 시 이용약관(SERVICE) 버전이 제공된 경우 동의를 저장한다 (기존 프론트 호환).
     * 버전이 null 이거나 빈 문자열이거나 해당 버전의 이용약관이 없으면 저장하지 않는다.
     *
     * @param user         가입 완료된 사용자
     * @param termsVersion 동의한 이용약관 버전 (nullable)
     */
    @Transactional
    public void agreeTermsIfProvided(User user, String termsVersion) {
        if (termsVersion == null || termsVersion.isBlank()) {
            return;
        }
        termsRepository.findByTypeAndVersion(TermsType.SERVICE, termsVersion)
            .ifPresent(terms -> saveAgreement(user, terms));
    }

    /**
     * 회원가입 시 약관 ID 목록이 제공된 경우, 그중 현재 유효한 약관에 대한 동의를 저장한다.
     * 가입 자체를 막지 않도록 유효하지 않은 ID 는 조용히 무시한다.
     * 빠진 약관은 로그인 시 {@link #needsTermsAgreement} 로 다시 동의를 받는다.
     *
     * @param user     가입 완료된 사용자
     * @param termsIds 동의한 약관 ID 목록 (nullable)
     */
    @Transactional
    public void agreeActiveTermsIfProvided(User user, List<Long> termsIds) {
        if (termsIds == null || termsIds.isEmpty()) {
            return;
        }
        Set<Long> requestedIds = new HashSet<>(termsIds);
        termsRepository.findAllByIsActiveTrue().stream()
            .filter(terms -> requestedIds.contains(terms.getId()))
            .forEach(terms -> saveAgreement(user, terms));
    }

    private void saveAgreement(User user, Terms terms) {
        if (userTermsAgreementRepository.existsByUserAndTerms(user, terms)) {
            return;
        }
        userTermsAgreementRepository.save(UserTermsAgreement.builder()
            .user(user)
            .terms(terms)
            .agreedAt(LocalDateTime.now())
            .build());
    }
}
