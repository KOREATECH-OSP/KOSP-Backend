package io.swkoreatech.kosp.domain.title.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.domain.title.api.TitleApi;
import io.swkoreatech.kosp.domain.title.dto.response.TitleListResponse;
import io.swkoreatech.kosp.domain.title.dto.response.TitleProgressResponse;
import io.swkoreatech.kosp.domain.title.dto.response.UserTitleListResponse;
import io.swkoreatech.kosp.domain.title.dto.response.UserTitleResponse;
import io.swkoreatech.kosp.domain.title.service.TitleProgressService;
import io.swkoreatech.kosp.domain.title.service.TitleService;
import io.swkoreatech.kosp.global.security.annotation.Permit;
import lombok.RequiredArgsConstructor;

/**
 * 칭호 유저 컨트롤러.
 * <p>{@link TitleApi}를 구현하여 칭호 조회 및 대표 칭호 설정 기능을 제공한다.</p>
 */
@RestController
@RequiredArgsConstructor
public class TitleController implements TitleApi {

    private final TitleService titleService;
    private final TitleProgressService titleProgressService;

    /** {@inheritDoc} */
    @Override
    @Permit(description = "내 칭호 목록 조회")
    public ResponseEntity<UserTitleListResponse> getMyTitles(User user) {
        return ResponseEntity.ok(titleService.getMyTitles(user));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(description = "내 칭호 진행도 조회")
    public ResponseEntity<List<TitleProgressResponse>> getMyTitleProgress(User user) {
        return ResponseEntity.ok(titleProgressService.getMyProgress(user));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(permitAll = true, description = "사용자 칭호 목록 조회")
    public ResponseEntity<UserTitleListResponse> getUserTitles(Long userId) {
        return ResponseEntity.ok(titleService.getUserTitles(userId));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(description = "대표 칭호 설정")
    public ResponseEntity<UserTitleResponse> setDisplayTitle(Long userTitleId, User user) {
        return ResponseEntity.ok(titleService.setDisplayTitle(userTitleId, user));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(permitAll = true, description = "전체 칭호 목록 조회")
    public ResponseEntity<TitleListResponse> getAllTitles() {
        return ResponseEntity.ok(titleService.getAllTitles());
    }
}
