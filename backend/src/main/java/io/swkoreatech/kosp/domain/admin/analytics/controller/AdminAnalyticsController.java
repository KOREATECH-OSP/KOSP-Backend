package io.swkoreatech.kosp.domain.admin.analytics.controller;

import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import io.swkoreatech.kosp.domain.admin.analytics.api.AdminAnalyticsApi;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.AnalyticsSummaryResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.service.AdminAnalyticsService;
import io.swkoreatech.kosp.global.security.annotation.Permit;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminAnalyticsController implements AdminAnalyticsApi {

    private final AdminAnalyticsService adminAnalyticsService;

    @Override
    @Permit(name = "admin:analytics:read", description = "접속 통계 조회")
    public ResponseEntity<AnalyticsSummaryResponse> getSummary() {
        return ResponseEntity.ok(adminAnalyticsService.getSummary());
    }

    @Override
    @Permit(name = "admin:analytics:read", description = "접속 통계 조회")
    public ResponseEntity<DailyAnalyticsResponse> getDaily(LocalDate from, LocalDate to) {
        return ResponseEntity.ok(adminAnalyticsService.getDailyStats(from, to));
    }

    @Override
    @Permit(name = "admin:analytics:read", description = "접속 통계 조회")
    public ResponseEntity<MonthlyAnalyticsResponse> getMonthly(String from, String to) {
        YearMonth fromMonth = from != null ? YearMonth.parse(from) : null;
        YearMonth toMonth = to != null ? YearMonth.parse(to) : null;
        return ResponseEntity.ok(adminAnalyticsService.getMonthlyStats(fromMonth, toMonth));
    }
}
