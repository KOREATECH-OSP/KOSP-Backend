package io.swkoreatech.kosp.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

/**
 * 약관 본문 마이그레이션(V41 이용약관 v1.1, V42 개인정보 수집·이용 동의 1.0)을 실제 PostgreSQL 에서 검증한다.
 *
 * <p>두 마이그레이션 모두 약관을 비활성으로 넣어야 한다. 활성화는 동의 화면이 배포된 뒤 따로 한다.</p>
 */
@DisplayName("V41·V42 약관 본문 마이그레이션")
class TermsContentMigrationTest {

    private static EmbeddedPostgres postgres;
    private static JdbcTemplate jdbc;

    @BeforeAll
    static void migrate() throws IOException {
        postgres = EmbeddedPostgres.start();
        DataSource dataSource = postgres.getPostgresDatabase();
        jdbc = new JdbcTemplate(dataSource);
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .migrate();
    }

    @AfterAll
    static void shutdown() throws IOException {
        postgres.close();
    }

    private static String content(String type, String version) {
        return jdbc.queryForObject(
            "SELECT content FROM terms WHERE type = ? AND version = ?", String.class, type, version);
    }

    @Test
    @DisplayName("활성 약관은 기존 이용약관 1.0 하나뿐이고, v1.1 과 개인정보 동의 1.0 은 비활성으로 들어간다")
    void newTermsAreInactive() {
        List<Map<String, Object>> rows =
            jdbc.queryForList("SELECT type, version, is_active FROM terms ORDER BY type, version");

        assertThat(rows)
            .extracting(row -> row.get("type"), row -> row.get("version"), row -> row.get("is_active"))
            .containsExactly(
                tuple("PRIVACY", "1.0", false),
                tuple("SERVICE", "1.0", true),
                tuple("SERVICE", "1.1", false));
    }

    @Test
    @DisplayName("개인정보 수집·이용 동의 본문은 사업단 표의 다섯 행 그대로다")
    void privacyContentMatchesAgencyTable() {
        assertThat(content("PRIVACY", "1.0").lines().toList()).containsExactly(
            "수집·이용목적: 회원 식별, GitHub 활동 연동, 포인트·랭킹·배지, 기타 회원 간 교류 지원 등 서비스 제공",
            "수집항목: 이름(또는 표시명), GitHub 사용자명, 프로필 이미지, GitHub 계정 식별정보, 저장소 및 활동정보 등",
            "서비스 내 공개항목: 이름(또는 표시명), 프로필 이미지, 사용자명, 포인트·순위 등",
            "공개범위: 로그인 회원",
            "보유기간: 회원 탈퇴 시까지");
    }

    @Test
    @DisplayName("이용약관 v1.1 은 사업단 수정안을 반영하고 템플릿 자리표시자·작업 메모를 담지 않는다")
    void serviceV11ReflectsAgencyDraft() {
        String v11 = content("SERVICE", "1.1");

        assertThat(v11)
            .startsWith("오픈소스 포탈 서비스 이용약관(안)")
            .contains("제1조(목적)")
            .contains("한국기술교육대학교")
            .contains("제7조(회원의 정보 보안)")
            .contains("5. 사이트는 랭킹, 배지, 챌린지 등 참여 현황을 제공하기 위하여")
            .contains("1. 본 약관은 2026년 12월 08일부터 시행합니다.")
            .doesNotContain("000대학교")
            .doesNotContain("<표>")
            .doesNotContain("제7조(사용자의 정보 보안)");
    }
}
