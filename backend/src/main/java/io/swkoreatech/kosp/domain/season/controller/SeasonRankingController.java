package io.swkoreatech.kosp.domain.season.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import io.swkoreatech.kosp.common.user.model.User;
import io.swkoreatech.kosp.domain.season.api.SeasonRankingApi;
import io.swkoreatech.kosp.domain.season.dto.response.MySeasonRankingResponse;
import io.swkoreatech.kosp.domain.season.dto.response.SeasonRankingListResponse;
import io.swkoreatech.kosp.domain.season.service.SeasonRankingService;
import io.swkoreatech.kosp.global.security.annotation.Permit;
import lombok.RequiredArgsConstructor;

/**
 * 시즌 랭킹 조회 컨트롤러.
 * <p>{@link SeasonRankingApi}를 구현하여 시즌 랭킹 조회 기능을 제공한다.</p>
 */
@RestController
@RequiredArgsConstructor
public class SeasonRankingController implements SeasonRankingApi {

    private final SeasonRankingService seasonRankingService;

    /** {@inheritDoc} */
    @Override
    @Permit(permitAll = true, description = "현재 시즌 랭킹 조회")
    public ResponseEntity<SeasonRankingListResponse> getCurrentRankings(Pageable pageable, User viewer) {
        return ResponseEntity.ok(maskForAnonymous(seasonRankingService.getRankings(pageable), viewer));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(permitAll = true, description = "특정 시즌 랭킹 조회")
    public ResponseEntity<SeasonRankingListResponse> getRankingsBySeason(Long seasonId, Pageable pageable, User viewer) {
        return ResponseEntity.ok(maskForAnonymous(seasonRankingService.getRankingsBySeason(seasonId, pageable), viewer));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(description = "현재 시즌 내 랭킹 조회")
    public ResponseEntity<MySeasonRankingResponse> getMyCurrentRanking(User user) {
        return ResponseEntity.ok(seasonRankingService.getMyRanking(user));
    }

    /** {@inheritDoc} */
    @Override
    @Permit(description = "특정 시즌 내 랭킹 조회")
    public ResponseEntity<MySeasonRankingResponse> getMyRankingBySeason(Long seasonId, User user) {
        return ResponseEntity.ok(seasonRankingService.getMyRankingBySeason(seasonId, user));
    }

    /** 비로그인(viewer == null)이면 이름을 가리고 프로필 이미지를 뺀다. 공개범위: 로그인 회원 */
    private SeasonRankingListResponse maskForAnonymous(SeasonRankingListResponse response, User viewer) {
        return viewer == null ? response.maskedForAnonymous() : response;
    }
}
