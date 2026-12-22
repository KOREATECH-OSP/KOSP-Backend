package io.swkoreatech.kosp.domain.ranking;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.swkoreatech.kosp.domain.github.dto.response.GithubRankingEntryResponse;
import io.swkoreatech.kosp.domain.github.dto.response.GithubRankingListResponse;
import io.swkoreatech.kosp.domain.season.dto.response.SeasonRankingEntryResponse;
import io.swkoreatech.kosp.domain.season.dto.response.SeasonRankingListResponse;

/**
 * 비로그인 랭킹 응답이 개인정보 수집·이용 동의의 공개범위("로그인 회원")를 지키는지 검증한다.
 *
 * <p>비로그인 응답에서는 이름을 가리고 프로필 이미지를 빼며, 순위·점수·페이지 정보는 그대로 둔다.</p>
 */
@DisplayName("랭킹 비로그인 마스킹")
class RankingAnonymousMaskingTest {

    private static final String AVATAR = "https://avatars.githubusercontent.com/u/1";

    @Test
    @DisplayName("시즌 랭킹: 이름을 가리고 프로필 이미지를 빼고, 나머지는 그대로 둔다")
    void seasonRanking() {
        SeasonRankingEntryResponse entry =
            new SeasonRankingEntryResponse(1, 10L, "윤우성", AVATAR, new BigDecimal("12.5"), null);
        SeasonRankingListResponse list =
            new SeasonRankingListResponse("2026-2", LocalDate.of(2026, 12, 31), List.of(entry), 170L, 0, 50);

        SeasonRankingListResponse masked = list.maskedForAnonymous();
        SeasonRankingEntryResponse maskedEntry = masked.rankings().get(0);

        assertThat(maskedEntry.userName()).isEqualTo("윤*성");
        assertThat(maskedEntry.profileImageUrl()).isNull();
        assertThat(maskedEntry.rank()).isEqualTo(1);
        assertThat(maskedEntry.userId()).isEqualTo(10L);
        assertThat(maskedEntry.totalScore()).isEqualByComparingTo("12.5");
        assertThat(masked.seasonName()).isEqualTo("2026-2");
        assertThat(masked.totalCount()).isEqualTo(170L);
        assertThat(masked.page()).isZero();
        assertThat(masked.size()).isEqualTo(50);
    }

    @Test
    @DisplayName("시즌 랭킹: 원본 응답은 바뀌지 않는다 (로그인 회원용)")
    void seasonRankingOriginalUntouched() {
        SeasonRankingEntryResponse entry =
            new SeasonRankingEntryResponse(1, 10L, "윤우성", AVATAR, BigDecimal.ONE, null);
        SeasonRankingListResponse list =
            new SeasonRankingListResponse("2026-2", LocalDate.of(2026, 12, 31), List.of(entry), 1L, 0, 50);

        list.maskedForAnonymous();

        assertThat(list.rankings().get(0).userName()).isEqualTo("윤우성");
        assertThat(list.rankings().get(0).profileImageUrl()).isEqualTo(AVATAR);
    }

    @Test
    @DisplayName("GitHub 랭킹: 이름을 가리고 프로필 이미지를 빼고, 점수는 그대로 둔다")
    void githubRanking() {
        GithubRankingEntryResponse entry = new GithubRankingEntryResponse(
            2, 20L, "남궁민수", AVATAR,
            new BigDecimal("8.0"), new BigDecimal("3.0"), new BigDecimal("1.0"), new BigDecimal("4.0"));
        GithubRankingListResponse list = new GithubRankingListResponse(List.of(entry), 170L, 0, 50);

        GithubRankingEntryResponse maskedEntry = list.maskedForAnonymous().rankings().get(0);

        assertThat(maskedEntry.userName()).isEqualTo("남**수");
        assertThat(maskedEntry.profileImageUrl()).isNull();
        assertThat(maskedEntry.rank()).isEqualTo(2);
        assertThat(maskedEntry.totalScore()).isEqualByComparingTo("8.0");
        assertThat(maskedEntry.impactScore()).isEqualByComparingTo("4.0");
        assertThat(list.rankings().get(0).userName()).isEqualTo("남궁민수");
    }
}
