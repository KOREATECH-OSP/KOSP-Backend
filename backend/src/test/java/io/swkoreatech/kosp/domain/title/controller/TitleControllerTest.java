package io.swkoreatech.kosp.domain.title.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.swkoreatech.kosp.global.common.IntegrationTestSupport;

@DisplayName("TitleController 통합 테스트")
class TitleControllerTest extends IntegrationTestSupport {

    @Test
    @DisplayName("비로그인으로 대표 칭호 설정 → 500 이 아니라 401 UNAUTHORIZED")
    void setDisplayTitle_unauthenticated_returns401() throws Exception {
        mockMvc.perform(put("/v1/users/me/titles/{userTitleId}/display", 1L))
            .andExpect(status().isUnauthorized());
    }
}
