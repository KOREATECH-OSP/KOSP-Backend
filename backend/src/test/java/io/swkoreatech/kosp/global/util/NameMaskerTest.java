package io.swkoreatech.kosp.global.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("NameMasker")
class NameMaskerTest {

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
        "윤우성, 윤*성",
        "남궁민수, 남**수",
        "김철, 김*",
        "김, *",
        "John Smith, J********h",
        "'  윤우성  ', 윤*성"
    })
    @DisplayName("첫 글자와 마지막 글자만 남기고 가운데를 가린다")
    void masksMiddle(String name, String expected) {
        assertThat(NameMasker.mask(name)).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("null·빈 문자열·공백은 그대로 돌려준다")
    void blankUnchanged(String name) {
        assertThat(NameMasker.mask(name)).isEqualTo(name);
    }
}
