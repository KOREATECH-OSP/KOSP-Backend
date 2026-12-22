package io.swkoreatech.kosp.domain.analytics.eventlistener;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import io.swkoreatech.kosp.domain.analytics.service.AnalyticsService;
import io.swkoreatech.kosp.domain.user.event.UserLoginEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 로그인 이벤트를 수신해 접속 통계를 기록하는 이벤트 리스너.
 *
 * <p>비동기(@Async)로 처리하여 로그인 응답 지연을 방지한다.
 * 통계 기록 실패가 로그인 흐름에 영향을 주지 않도록 예외를 내부에서 처리한다.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsLoginEventListener {

    private final AnalyticsService analyticsService;

    @Async
    @EventListener
    public void handle(UserLoginEvent event) {
        try {
            analyticsService.recordVisit(event.getUserId());
        } catch (Exception e) {
            log.error("[Analytics] userId={} 방문 기록 실패. 로그인 흐름에는 영향 없음. error={}",
                event.getUserId(), e.getMessage(), e);
        }
    }
}
