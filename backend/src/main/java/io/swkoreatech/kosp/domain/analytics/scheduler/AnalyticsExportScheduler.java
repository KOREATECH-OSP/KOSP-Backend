package io.swkoreatech.kosp.domain.analytics.scheduler;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import io.swkoreatech.kosp.domain.analytics.model.AnalyticsExportJob;
import io.swkoreatech.kosp.domain.analytics.repository.AnalyticsExportJobRepository;
import io.swkoreatech.kosp.domain.analytics.service.AnalyticsExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 접속 통계 S3 내보내기 스케줄러.
 *
 * <ul>
 *   <li>매일 00:10 KST: 전날 방문자 데이터를 S3에 내보낸다.</li>
 *   <li>매일 01:00 KST: FAILED 상태 잡을 재시도한다.</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsExportScheduler {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final AnalyticsExportService analyticsExportService;
    private final AnalyticsExportJobRepository analyticsExportJobRepository;

    @Scheduled(cron = "0 10 0 * * *", zone = "Asia/Seoul")
    public void exportYesterday() {
        LocalDate yesterday = LocalDate.now(KST).minusDays(1);
        log.info("[Analytics Scheduler] 전날 내보내기 시작: date={}", yesterday);
        analyticsExportService.export(yesterday);
    }

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Seoul")
    public void retryFailed() {
        List<AnalyticsExportJob> failedJobs = analyticsExportJobRepository.findAllByStatus("FAILED");
        if (failedJobs.isEmpty()) {
            return;
        }
        log.info("[Analytics Scheduler] FAILED 잡 재시도: {}건", failedJobs.size());
        for (AnalyticsExportJob job : failedJobs) {
            analyticsExportService.export(job.getVisitDate());
        }
    }
}
