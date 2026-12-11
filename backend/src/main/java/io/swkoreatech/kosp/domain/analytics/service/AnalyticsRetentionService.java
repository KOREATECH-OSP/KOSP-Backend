package io.swkoreatech.kosp.domain.analytics.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.domain.analytics.model.AnalyticsExportJob;
import io.swkoreatech.kosp.domain.analytics.repository.AnalyticsExportJobRepository;
import io.swkoreatech.kosp.domain.analytics.repository.UserDailyVisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 접속 통계 DB 보관 기간 관리 서비스.
 *
 * <p>S3 내보내기가 완료(SUCCESS)된 날짜 중 보관 기간을 초과한 행을
 * user_daily_visits에서 삭제한다. analytics_export_jobs는 삭제하지 않는다.
 * 삭제 대상은 S3 export 성공 확인 후에만 처리하여 데이터 유실을 방지한다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsRetentionService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    @Value("${analytics.db-retention-months:3}")
    private int dbRetentionMonths;

    private final UserDailyVisitRepository userDailyVisitRepository;
    private final AnalyticsExportJobRepository analyticsExportJobRepository;

    /**
     * 보관 기간을 초과하고 S3 내보내기가 성공한 날짜의 방문 기록을 DB에서 삭제한다.
     *
     * @return 삭제된 행 수
     */
    @Transactional
    public int purgeExpiredVisits() {
        LocalDate cutoff = LocalDate.now(KST).minusMonths(dbRetentionMonths);

        List<AnalyticsExportJob> exportedJobs = analyticsExportJobRepository
            .findAllByStatusAndVisitDateBefore("SUCCESS", cutoff);

        if (exportedJobs.isEmpty()) {
            log.info("[Analytics Retention] 삭제 대상 없음 (cutoff={})", cutoff);
            return 0;
        }

        List<LocalDate> datesToDelete = exportedJobs.stream()
            .map(AnalyticsExportJob::getVisitDate)
            .toList();

        int deleted = userDailyVisitRepository.deleteAllByVisitDateIn(datesToDelete);
        log.info("[Analytics Retention] 삭제 완료: {}일치 {}건 (cutoff={})",
            datesToDelete.size(), deleted, cutoff);
        return deleted;
    }
}
