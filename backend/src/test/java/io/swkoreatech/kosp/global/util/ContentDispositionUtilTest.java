package io.swkoreatech.kosp.global.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ContentDispositionUtil - RFC 5987 파일명 인코딩")
class ContentDispositionUtilTest {

    /** 헤더 값에서 filename* 부분을 디코딩해 되돌린다. */
    private String decodedFileName(String header) {
        String marker = "filename*=UTF-8''";
        int index = header.indexOf(marker);
        if (index < 0) {
            return null;
        }
        return URLDecoder.decode(header.substring(index + marker.length()), StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("한글 파일명이 RFC 5987 로 인코딩된다")
    void encodesKorean() {
        String header = ContentDispositionUtil.attachment("홍길동 이력서.hwpx", "이력서.hwpx");

        assertThat(header).startsWith("attachment; filename*=UTF-8''");
        // 원문이 그대로 들어가면 헤더가 깨진다
        assertThat(header).doesNotContain("홍길동");
        assertThat(decodedFileName(header)).isEqualTo("홍길동 이력서.hwpx");
    }

    @Test
    @DisplayName("공백은 %20 으로 인코딩된다 (+ 가 아니라)")
    void encodesSpaceAsPercent20() {
        String header = ContentDispositionUtil.attachment("my resume.hwpx", "이력서.hwpx");
        assertThat(header).contains("%20").doesNotContain("+");
    }

    @Test
    @DisplayName("CR/LF 가 제거되어 헤더 인젝션이 차단된다")
    void stripsCrLf() {
        String malicious = "이력서\r\nSet-Cookie: evil=1.hwpx";
        String header = ContentDispositionUtil.attachment(malicious, "이력서.hwpx");

        assertThat(header).doesNotContain("\r").doesNotContain("\n");
        assertThat(decodedFileName(header)).doesNotContain("\r").doesNotContain("\n");
    }

    @Test
    @DisplayName("경로 구분자와 윈도 예약문자가 제거된다")
    void stripsPathSeparators() {
        String header = ContentDispositionUtil.attachment("../../etc/pa:ss*wd?.hwpx", "이력서.hwpx");
        String decoded = decodedFileName(header);

        assertThat(decoded).doesNotContain("/").doesNotContain("\\")
            .doesNotContain(":").doesNotContain("*").doesNotContain("?");
    }

    @Test
    @DisplayName("제어문자가 제거된다")
    void stripsControlCharacters() {
        String header = ContentDispositionUtil.attachment("이력\u0000서\u0007.hwpx", "이력서.hwpx");
        assertThat(decodedFileName(header)).isEqualTo("이력서.hwpx");
    }

    @Test
    @DisplayName("비어 있으면 fallback 을 쓴다")
    void usesFallback() {
        assertThat(decodedFileName(ContentDispositionUtil.attachment("", "이력서.hwpx")))
            .isEqualTo("이력서.hwpx");
        assertThat(decodedFileName(ContentDispositionUtil.attachment(null, "이력서.hwpx")))
            .isEqualTo("이력서.hwpx");
        assertThat(decodedFileName(ContentDispositionUtil.attachment("///", "이력서.hwpx")))
            .isEqualTo("이력서.hwpx");
    }

    @Test
    @DisplayName("fallback 까지 비면 attachment 만 반환한다")
    void bareAttachment() {
        assertThat(ContentDispositionUtil.attachment(null, null)).isEqualTo("attachment");
    }

    @Test
    @DisplayName("아주 긴 파일명은 확장자를 살린 채 잘린다")
    void truncatesLongName() {
        String longName = "가".repeat(500) + ".hwpx";
        String decoded = decodedFileName(ContentDispositionUtil.attachment(longName, "이력서.hwpx"));

        assertThat(decoded).endsWith(".hwpx");
        assertThat(decoded.length()).isLessThan(200);
    }

    @Test
    @DisplayName("이모지가 포함돼도 인코딩·디코딩이 왕복한다")
    void handlesEmoji() {
        String name = "🚀 이력서.hwpx";
        assertThat(decodedFileName(ContentDispositionUtil.attachment(name, "이력서.hwpx")))
            .isEqualTo(name);
    }
}
