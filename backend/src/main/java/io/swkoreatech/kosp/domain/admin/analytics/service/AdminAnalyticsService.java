package io.swkoreatech.kosp.domain.admin.analytics.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.domain.admin.analytics.dto.response.AnalyticsSummaryResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse.DailyEntry;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse.MonthlyEntry;
import io.swkoreatech.kosp.domain.analytics.repository.UserDailyVisitRepository;
import io.swkoreatech.kosp.domain.analytics.service.AnalyticsAthenaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final int MAX_DAILY_RANGE_DAYS = 90;
    private static final int MAX_MONTHLY_RANGE_MONTHS = 24;

    @Value("${analytics.db-retention-months:3}")
    private int dbRetentionMonths;

    private final UserDailyVisitRepository userDailyVisitRepository;
    private final AnalyticsAthenaService analyticsAthenaService;

    public AnalyticsSummaryResponse getSummary() {
        LocalDate today = LocalDate.now(KST);
        YearMonth thisMonth = YearMonth.now(KST);

        long todayDau = userDailyVisitRepository.countDau(today);
        long thisMonthMau = userDailyVisitRepository.countMau(
            thisMonth.atDay(1),
            thisMonth.atEndOfMonth()
        );

        return new AnalyticsSummaryResponse(todayDau, thisMonthMau);
    }

    public DailyAnalyticsResponse getDailyStats(LocalDate from, LocalDate to) {
        LocalDate effectiveTo = to != null ? to : LocalDate.now(KST);
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(29);

        if (effectiveFrom.plusDays(MAX_DAILY_RANGE_DAYS).isBefore(effectiveTo)) {
            effectiveFrom = effectiveTo.minusDays(MAX_DAILY_RANGE_DAYS);
        }

        // dbCutoff 이전 날짜 → S3 (Athena), 이후 → DB
        LocalDate dbCutoff = LocalDate.now(KST).minusMonths(dbRetentionMonths);

        List<DailyEntry> result = new ArrayList<>();

        if (effectiveFrom.isBefore(dbCutoff)) {
            LocalDate athenaTo = effectiveTo.isBefore(dbCutoff) ? effectiveTo : dbCutoff.minusDays(1);
            try {
                result.addAll(analyticsAthenaService.queryDailyDau(effectiveFrom, athenaTo));
            } catch (Exception e) {
                log.warn("[Analytics] Athena 일별 DAU 조회 실패, 건너뜀: {}", e.getMessage());
            }
        }

        LocalDate dbFrom = effectiveFrom.isBefore(dbCutoff) ? dbCutoff : effectiveFrom;
        if (!dbFrom.isAfter(effectiveTo)) {
            List<Object[]> rows = userDailyVisitRepository.findDailyDauBetween(dbFrom, effectiveTo);
            rows.stream()
                .map(row -> new DailyEntry(
                    ((java.sql.Date) row[0]).toLocalDate(),
                    ((Number) row[1]).longValue()
                ))
                .forEach(result::add);
        }

        return new DailyAnalyticsResponse(result);
    }

    public MonthlyAnalyticsResponse getMonthlyStats(YearMonth from, YearMonth to) {
        YearMonth effectiveTo = to != null ? to : YearMonth.now(KST);
        YearMonth effectiveFrom = from != null ? from : effectiveTo.minusMonths(11);

        if (effectiveFrom.plusMonths(MAX_MONTHLY_RANGE_MONTHS).isBefore(effectiveTo)) {
            effectiveFrom = effectiveTo.minusMonths(MAX_MONTHLY_RANGE_MONTHS);
        }

        // dbCutoff 이전 월 → S3 (Athena), 이후 → DB
        YearMonth dbCutoff = YearMonth.now(KST).minusMonths(dbRetentionMonths);

        List<MonthlyEntry> result = new ArrayList<>();

        if (effectiveFrom.isBefore(dbCutoff)) {
            YearMonth athenaTo = effectiveTo.isBefore(dbCutoff) ? effectiveTo : dbCutoff.minusMonths(1);
            try {
                result.addAll(analyticsAthenaService.queryMonthlyMau(effectiveFrom, athenaTo));
            } catch (Exception e) {
                log.warn("[Analytics] Athena 월별 MAU 조회 실패, 건너뜀: {}", e.getMessage());
            }
        }

        YearMonth dbFrom = effectiveFrom.isBefore(dbCutoff) ? dbCutoff : effectiveFrom;
        if (!dbFrom.isAfter(effectiveTo)) {
            List<Object[]> rows = userDailyVisitRepository.findMonthlyMauBetween(
                dbFrom.atDay(1),
                effectiveTo.atEndOfMonth()
            );
            rows.stream()
                .map(row -> new MonthlyEntry(
                    ((java.sql.Date) row[0]).toLocalDate(),
                    ((Number) row[1]).longValue()
                ))
                .forEach(result::add);
        }

        return new MonthlyAnalyticsResponse(result);
    }
}
