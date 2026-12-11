package io.swkoreatech.kosp.domain.admin.analytics.api;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.AnalyticsSummaryResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse;

@Tag(name = "Admin - Analytics", description = "관리자 전용 접속 통계 API")
@RequestMapping("/v1/admin/analytics")
public interface AdminAnalyticsApi {

    @Operation(summary = "오늘 DAU · 이번 달 MAU 요약")
    @GetMapping("/summary")
    ResponseEntity<AnalyticsSummaryResponse> getSummary();

    @Operation(summary = "날짜별 DAU 추이 (최대 90일)")
    @GetMapping("/daily")
    ResponseEntity<DailyAnalyticsResponse> getDaily(
        @Parameter(description = "시작일 (YYYY-MM-DD), 미입력 시 종료일 기준 30일 전")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @Parameter(description = "종료일 (YYYY-MM-DD), 미입력 시 오늘")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    );

    @Operation(summary = "월별 MAU 추이 (최대 24개월)")
    @GetMapping("/monthly")
    ResponseEntity<MonthlyAnalyticsResponse> getMonthly(
        @Parameter(description = "시작 월 (YYYY-MM), 미입력 시 종료 월 기준 12개월 전")
        @RequestParam(required = false) String from,
        @Parameter(description = "종료 월 (YYYY-MM), 미입력 시 이번 달")
        @RequestParam(required = false) String to
    );
}
