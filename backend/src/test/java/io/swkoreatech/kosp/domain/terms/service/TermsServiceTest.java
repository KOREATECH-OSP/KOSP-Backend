package io.swkoreatech.kosp.domain.terms.service;

import static io.swkoreatech.kosp.global.common.fixture.TestUserFixture.createUser;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import io.swkoreatech.kosp.common.auth.model.Role;
import io.swkoreatech.kosp.common.exception.ExceptionMessage;
import io.swkoreatech.kosp.common.exception.GlobalException;
import io.swkoreatech.kosp.common.terms.model.Terms;
import io.swkoreatech.kosp.common.terms.model.TermsType;
import io.swkoreatech.kosp.common.terms.model.UserTermsAgreement;
import io.swkoreatech.kosp.common.terms.repository.TermsRepository;
import io.swkoreatech.kosp.common.terms.repository.UserTermsAgreementRepository;
import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.common.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("TermsService 단위 테스트")
class TermsServiceTest {

    @InjectMocks
    private TermsService termsService;

    @Mock
    private TermsRepository termsRepository;

    @Mock
    private UserTermsAgreementRepository userTermsAgreementRepository;

    @Mock
    private UserRepository userRepository;

    private static Terms createTerms(Long id, TermsType type) {
        Terms terms = Terms.builder()
            .type(type)
            .version("1.0")
            .title(type.name())
            .content("본문")
            .isActive(true)
            .build();
        ReflectionTestUtils.setField(terms, "id", id);
        return terms;
    }

    private static User createUserWithRole(Long id, boolean canAccessAdmin) {
        User user = createUser(id);
        user.getRoles().add(Role.builder()
            .name(canAccessAdmin ? "ROLE_ADMIN" : "ROLE_STUDENT")
            .canAccessAdmin(canAccessAdmin)
            .build());
        return user;
    }

    private final Terms service = createTerms(1L, TermsType.SERVICE);
    private final Terms privacy = createTerms(2L, TermsType.PRIVACY);

    @Nested
    @DisplayName("needsTermsAgreement 메서드")
    class NeedsTermsAgreementTest {

        @Test
        @DisplayName("활성 약관 전체에 동의했으면 false를 반환한다")
        void returnsFalse_whenAgreedToAll() {
            User user = createUserWithRole(1L, false);
            List<Terms> active = List.of(service, privacy);
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(active);
            given(userTermsAgreementRepository.countByUserAndTermsIn(user, active)).willReturn(2L);

            assertThat(termsService.needsTermsAgreement(user)).isFalse();
        }

        @Test
        @DisplayName("활성 약관 중 일부에만 동의했으면 true를 반환한다 (기존 이용약관 동의자)")
        void returnsTrue_whenAgreedToSome() {
            User user = createUserWithRole(1L, false);
            List<Terms> active = List.of(service, privacy);
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(active);
            given(userTermsAgreementRepository.countByUserAndTermsIn(user, active)).willReturn(1L);

            assertThat(termsService.needsTermsAgreement(user)).isTrue();
        }

        @Test
        @DisplayName("활성 약관이 없으면 false를 반환한다")
        void returnsFalse_whenNoActiveTerms() {
            User user = createUserWithRole(1L, false);
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(List.of());

            assertThat(termsService.needsTermsAgreement(user)).isFalse();
        }

        @Test
        @DisplayName("관리자 페이지 접근 권한이 있는 역할 보유자는 면제한다")
        void returnsFalse_whenAdmin() {
            User user = createUserWithRole(1L, true);

            assertThat(termsService.needsTermsAgreement(user)).isFalse();
            verify(termsRepository, never()).findAllByIsActiveTrueOrderByIdAsc();
        }
    }

    @Nested
    @DisplayName("getTermsToAgree 메서드")
    class GetTermsToAgreeTest {

        @Test
        @DisplayName("활성 약관 전체가 포함되면 활성 약관 목록을 반환한다")
        void returnsActiveTerms_whenAllIncluded() {
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(List.of(service, privacy));

            assertThat(termsService.getTermsToAgree(List.of(2L, 1L))).containsExactly(service, privacy);
        }

        @Test
        @DisplayName("활성 약관이 누락되면 TERMS_AGREEMENT_INCOMPLETE 예외가 발생한다")
        void throwsException_whenMissing() {
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(List.of(service, privacy));

            assertThatThrownBy(() -> termsService.getTermsToAgree(List.of(1L)))
                .isInstanceOf(GlobalException.class)
                .hasMessage(ExceptionMessage.TERMS_AGREEMENT_INCOMPLETE.getMessage());
        }

        @Test
        @DisplayName("유효하지 않은 약관이 포함되면 TERMS_NOT_ACTIVE 예외가 발생한다")
        void throwsException_whenInactiveIncluded() {
            given(termsRepository.findAllByIsActiveTrueOrderByIdAsc()).willReturn(List.of(service, privacy));

            assertThatThrownBy(() -> termsService.getTermsToAgree(List.of(1L, 2L, 99L)))
                .isInstanceOf(GlobalException.class)
                .hasMessage(ExceptionMessage.TERMS_NOT_ACTIVE.getMessage());
        }
    }

    @Nested
    @DisplayName("saveAgreements 메서드")
    class SaveAgreementsTest {

        @Test
        @DisplayName("이미 동의한 약관은 건너뛰고 나머지만 저장한다")
        void savesOnlyNewAgreements() {
            User user = createUserWithRole(1L, false);
            given(userTermsAgreementRepository.existsByUserAndTerms(user, service)).willReturn(true);
            given(userTermsAgreementRepository.existsByUserAndTerms(user, privacy)).willReturn(false);

            termsService.saveAgreements(user, List.of(service, privacy));

            verify(userTermsAgreementRepository, times(1)).save(any(UserTermsAgreement.class));
        }
    }
}
