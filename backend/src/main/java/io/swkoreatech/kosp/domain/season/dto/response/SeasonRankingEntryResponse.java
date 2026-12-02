package io.swkoreatech.kosp.domain.season.dto.response;

import java.math.BigDecimal;

import io.swkoreatech.kosp.common.season.model.SeasonRankingScore;
import io.swkoreatech.kosp.common.season.model.enums.SeasonTier;
import io.swkoreatech.kosp.global.util.NameMasker;

/**
 * 시즌 랭킹 단건 응답 DTO.
 *
 * @param rank            순위 (동점자는 공동 순위)
 * @param userId          유저 ID
 * @param userName        유저 이름
 * @param profileImageUrl 프로필 이미지 URL (GitHub 아바타)
 * @param totalScore      총점
 * @param tier            티어
 */
public record SeasonRankingEntryResponse(
    Integer rank,
    Long userId,
    String userName,
    String profileImageUrl,
    BigDecimal totalScore,
    SeasonTier tier
) {
    public static SeasonRankingEntryResponse from(SeasonRankingScore score) {
        String profileImageUrl = score.getUser().getGithubUser() != null
            ? score.getUser().getGithubUser().getGithubAvatarUrl()
            : null;
        return new SeasonRankingEntryResponse(
            score.getRankInSeason(),
            score.getUser().getId(),
            score.getUser().getName(),
            profileImageUrl,
            score.getTotalScore(),
            score.getTier()
        );
    }

    /**
     * 비로그인 이용자용 응답을 만든다. 이름을 가리고 프로필 이미지를 뺀다.
     * <p>개인정보 수집·이용 동의의 공개범위("로그인 회원")를 따른다.</p>
     */
    public SeasonRankingEntryResponse masked() {
        return new SeasonRankingEntryResponse(rank, userId, NameMasker.mask(userName), null, totalScore, tier);
    }
}
