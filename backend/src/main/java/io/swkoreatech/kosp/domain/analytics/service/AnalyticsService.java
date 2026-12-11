package io.swkoreatech.kosp.domain.analytics.service;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.domain.analytics.repository.UserDailyVisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 접속 통계 서비스.
 *
 * <p>로그인 성공 이벤트({@code UserLoginEvent})를 수신한
 * {@code AnalyticsLoginEventListener}에서 호출된다.
 * 서버 KST 날짜 기준으로 user_daily_visits에 방문을 기록하며,
 * 같은 날 중복 로그인은 ON CONFLICT DO NOTHING으로 무시한다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final UserDailyVisitRepository userDailyVisitRepository;

    /**
     * 로그인한 사용자의 오늘(KST) 방문을 기록한다.
     * 이미 오늘 방문 기록이 있으면 무시한다.
     *
     * @param userId 로그인한 사용자 ID
     */
    @Transactional
    public void recordVisit(Long userId) {
        LocalDate today = LocalDate.now(KST);
        userDailyVisitRepository.upsertVisit(userId, today);
        log.debug("[Analytics] userId={} visit recorded for date={}", userId, today);
    }
}
