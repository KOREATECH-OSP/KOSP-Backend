package io.swkoreatech.kosp.domain.resume.service;

import static io.swkoreatech.kosp.global.common.fixture.TestUserFixture.createUser;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swkoreatech.kosp.common.exception.ExceptionMessage;
import io.swkoreatech.kosp.common.exception.GlobalException;
import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.domain.resume.dto.response.ResumeListResponse;
import io.swkoreatech.kosp.domain.resume.model.UserResume;
import io.swkoreatech.kosp.domain.resume.repository.UserResumeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResumeService 단위 테스트 - 이력서 최소 1개 보장")
class ResumeServiceTest {

    @InjectMocks
    private ResumeService resumeService;

    @Mock
    private UserResumeRepository userResumeRepository;

    /** 실제 직렬화 동작이 필요하므로 mock 대신 실제 ObjectMapper 를 주입한다. */
    private final ObjectMapper objectMapper = new ObjectMapper();

    private UserResume resume(Long id, User user, boolean isDefault, String json) {
        UserResume r = UserResume.builder().user(user).resumeData(json).isDefault(isDefault).build();
        ReflectionTestUtils.setField(r, "id", id);
        return r;
    }

    private void injectObjectMapper() {
        ReflectionTestUtils.setField(resumeService, "objectMapper", objectMapper);
    }

    @Nested
    @DisplayName("getMyResumes 메서드")
    class GetMyResumesTest {

        @Test
        @DisplayName("이력서가 0개면 기본 이력서 1개를 자동 생성한다")
        void createsDefaultResume_whenNoResumeExists() {
            // given
            injectObjectMapper();
            User user = createUser(1L);
            given(userResumeRepository.findAllByUserIdOrderByUpdatedAtDesc(1L)).willReturn(List.of());
            given(userResumeRepository.save(any(UserResume.class)))
                .willAnswer(inv -> {
                    UserResume saved = inv.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 10L);
                    return saved;
                });

            // when
            ResumeListResponse response = resumeService.getMyResumes(user);

            // then
            ArgumentCaptor<UserResume> captor = ArgumentCaptor.forClass(UserResume.class);
            then(userResumeRepository).should().save(captor.capture());
            assertThat(captor.getValue().isDefault()).isTrue();
            assertThat(captor.getValue().getResumeData()).contains("\"isPublic\":false");
            assertThat(response.totalCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("이력서가 이미 있으면 자동 생성하지 않는다")
        void doesNotCreate_whenResumeExists() {
            // given
            injectObjectMapper();
            User user = createUser(1L);
            given(userResumeRepository.findAllByUserIdOrderByUpdatedAtDesc(1L))
                .willReturn(List.of(resume(1L, user, true, "{\"resumeTitle\":\"A\"}")));

            // when
            ResumeListResponse response = resumeService.getMyResumes(user);

            // then
            then(userResumeRepository).should(never()).save(any(UserResume.class));
            assertThat(response.totalCount()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("deleteResumeById 메서드")
    class DeleteResumeTest {

        @Test
        @DisplayName("이력서가 1개뿐이면 삭제를 거부한다")
        void throwsException_whenDeletingLastResume() {
            // given
            User user = createUser(1L);
            UserResume only = resume(1L, user, true, "{}");
            given(userResumeRepository.findAllByUserIdForUpdate(1L)).willReturn(List.of(only));

            // when & then
            assertThatThrownBy(() -> resumeService.deleteResumeById(user, 1L))
                .isInstanceOf(GlobalException.class)
                .hasMessage(ExceptionMessage.LAST_RESUME_CANNOT_BE_DELETED.getMessage());
            then(userResumeRepository).should(never()).delete(any(UserResume.class));
        }

        @Test
        @DisplayName("이력서가 2개면 1개를 삭제할 수 있다")
        void deletesResume_whenMoreThanOneExists() {
            // given
            User user = createUser(1L);
            UserResume first = resume(1L, user, true, "{}");
            UserResume second = resume(2L, user, false, "{}");
            given(userResumeRepository.findAllByUserIdForUpdate(1L)).willReturn(List.of(first, second));
            given(userResumeRepository.findByUserIdAndIsDefaultTrue(1L)).willReturn(Optional.of(first));

            // when
            resumeService.deleteResumeById(user, 2L);

            // then
            then(userResumeRepository).should().delete(second);
        }

        @Test
        @DisplayName("기본 이력서를 삭제하면 남은 이력서 중 최신 것이 기본으로 승격된다")
        void promotesNewDefault_whenDefaultResumeDeleted() {
            // given
            User user = createUser(1L);
            UserResume defaultResume = resume(1L, user, true, "{}");
            UserResume other = resume(2L, user, false, "{}");
            given(userResumeRepository.findAllByUserIdForUpdate(1L))
                .willReturn(List.of(defaultResume, other));
            // 삭제 후에는 기본 이력서가 없는 상태
            given(userResumeRepository.findByUserIdAndIsDefaultTrue(1L)).willReturn(Optional.empty());
            given(userResumeRepository.findAllByUserIdOrderByUpdatedAtDesc(1L)).willReturn(List.of(other));

            // when
            resumeService.deleteResumeById(user, 1L);

            // then
            then(userResumeRepository).should().delete(defaultResume);
            assertThat(other.isDefault()).isTrue();
        }

        @Test
        @DisplayName("본인 소유가 아닌 이력서는 404로 막는다")
        void throwsNotFound_whenResumeNotOwned() {
            // given
            User user = createUser(1L);
            given(userResumeRepository.findAllByUserIdForUpdate(1L))
                .willReturn(List.of(resume(1L, user, true, "{}"), resume(2L, user, false, "{}")));

            // when & then
            assertThatThrownBy(() -> resumeService.deleteResumeById(user, 999L))
                .isInstanceOf(GlobalException.class)
                .hasMessage(ExceptionMessage.NOT_FOUND.getMessage());
        }
    }
}
