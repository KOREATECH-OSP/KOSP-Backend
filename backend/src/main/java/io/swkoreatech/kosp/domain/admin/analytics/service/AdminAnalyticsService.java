package io.swkoreatech.kosp.domain.admin.analytics.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.domain.admin.analytics.dto.response.AnalyticsSummaryResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse.DailyEntry;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse.MonthlyEntry;
import io.swkoreatech.kosp.domain.analytics.repository.UserDailyVisitRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final int MAX_DAILY_RANGE_DAYS = 90;
    private static final int MAX_MONTHLY_RANGE_MONTHS = 24;

    private final UserDailyVisitRepository userDailyVisitRepository;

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

        List<Object[]> rows = userDailyVisitRepository.findDailyDauBetween(effectiveFrom, effectiveTo);
        List<DailyEntry> data = rows.stream()
            .map(row -> new DailyEntry(
                ((java.sql.Date) row[0]).toLocalDate(),
                ((Number) row[1]).longValue()
            ))
            .toList();

        return new DailyAnalyticsResponse(data);
    }

    public MonthlyAnalyticsResponse getMonthlyStats(YearMonth from, YearMonth to) {
        YearMonth effectiveTo = to != null ? to : YearMonth.now(KST);
        YearMonth effectiveFrom = from != null ? from : effectiveTo.minusMonths(11);

        if (effectiveFrom.plusMonths(MAX_MONTHLY_RANGE_MONTHS).isBefore(effectiveTo)) {
            effectiveFrom = effectiveTo.minusMonths(MAX_MONTHLY_RANGE_MONTHS);
        }

        List<Object[]> rows = userDailyVisitRepository.findMonthlyMauBetween(
            effectiveFrom.atDay(1),
            effectiveTo.atEndOfMonth()
        );
        List<MonthlyEntry> data = rows.stream()
            .map(row -> new MonthlyEntry(
                ((java.sql.Date) row[0]).toLocalDate(),
                ((Number) row[1]).longValue()
            ))
            .toList();

        return new MonthlyAnalyticsResponse(data);
    }
}
