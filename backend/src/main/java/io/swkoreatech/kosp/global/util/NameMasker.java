package io.swkoreatech.kosp.global.util;

/**
 * 비로그인 이용자에게 보여줄 이름을 가리는 유틸.
 *
 * <p>개인정보 수집·이용 동의의 공개범위가 "로그인 회원"이므로, 비로그인 응답에서는 이름을 가린다.
 * 첫 글자와 마지막 글자만 남기고 가운데를 {@code *} 로 바꾼다. 두 글자 이름은 첫 글자만 남긴다.</p>
 *
 * <pre>
 * 윤우성     → 윤*성
 * 남궁민수   → 남**수
 * 김철       → 김*
 * John Smith → J********h
 * </pre>
 */
public final class NameMasker {

    private static final char MASK = '*';

    private NameMasker() {
    }

    /**
     * 이름을 가린다.
     *
     * @param name 원래 이름 (nullable)
     * @return 가린 이름. null 이나 공백이면 그대로 돌려준다
     */
    public static String mask(String name) {
        if (name == null || name.isBlank()) {
            return name;
        }
        int[] codePoints = name.strip().codePoints().toArray();
        int length = codePoints.length;
        if (length == 1) {
            return String.valueOf(MASK);
        }

        StringBuilder masked = new StringBuilder().appendCodePoint(codePoints[0]);
        if (length == 2) {
            return masked.append(MASK).toString();
        }
        masked.append(String.valueOf(MASK).repeat(length - 2));
        return masked.appendCodePoint(codePoints[length - 1]).toString();
    }
}
