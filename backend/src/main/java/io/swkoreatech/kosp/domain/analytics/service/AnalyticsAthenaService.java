package io.swkoreatech.kosp.domain.analytics.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.swkoreatech.kosp.domain.admin.analytics.dto.response.DailyAnalyticsResponse.DailyEntry;
import io.swkoreatech.kosp.domain.admin.analytics.dto.response.MonthlyAnalyticsResponse.MonthlyEntry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.athena.AthenaClient;
import software.amazon.awssdk.services.athena.model.Datum;
import software.amazon.awssdk.services.athena.model.GetQueryExecutionRequest;
import software.amazon.awssdk.services.athena.model.GetQueryResultsRequest;
import software.amazon.awssdk.services.athena.model.QueryExecutionContext;
import software.amazon.awssdk.services.athena.model.QueryExecutionState;
import software.amazon.awssdk.services.athena.model.QueryExecutionStatus;
import software.amazon.awssdk.services.athena.model.ResultConfiguration;
import software.amazon.awssdk.services.athena.model.Row;
import software.amazon.awssdk.services.athena.model.StartQueryExecutionRequest;

/**
 * Athena를 통해 S3에 보관된 과거 접속 통계를 조회하는 서비스.
 *
 * <p>DB 보관 기간을 초과한 데이터는 S3(analytics/visitors/)에만 존재하며
 * Athena SQL로 집계한다. 쿼리 완료까지 최대 30초 대기한다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsAthenaService {

    private static final int POLL_MAX_RETRIES = 30;
    private static final long POLL_INTERVAL_MS = 1_000L;

    @Value("${analytics.athena.database}")
    private String database;

    @Value("${analytics.athena.table:visitors}")
    private String table;

    @Value("${analytics.athena.output-bucket}")
    private String outputBucket;

    private final AthenaClient athenaClient;

    /**
     * 날짜 범위의 일별 DAU를 Athena로 집계한다.
     *
     * @param from 시작일 (포함)
     * @param to   종료일 (포함)
     * @return 날짜별 DAU 목록 (날짜 오름차순)
     */
    public List<DailyEntry> queryDailyDau(LocalDate from, LocalDate to) {
        String sql = String.format("""
            SELECT visit_date, COUNT(DISTINCT visitor_key) AS dau
            FROM "%s"."%s"
            WHERE visit_date BETWEEN DATE '%s' AND DATE '%s'
            GROUP BY visit_date
            ORDER BY visit_date
            """, database, table, from, to);

        log.info("[Athena] 일별 DAU 쿼리: from={} to={}", from, to);
        List<Row> rows = runQuery(sql);

        List<DailyEntry> result = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) { // 첫 행은 헤더
            List<Datum> data = rows.get(i).data();
            LocalDate date = LocalDate.parse(data.get(0).varCharValue());
            long dau = Long.parseLong(data.get(1).varCharValue());
            result.add(new DailyEntry(date, dau));
        }
        return result;
    }

    /**
     * 월 범위의 월별 MAU를 Athena로 집계한다.
     *
     * @param from 시작 월 (포함)
     * @param to   종료 월 (포함)
     * @return 월별 MAU 목록 (월 오름차순, date는 해당 월의 1일)
     */
    public List<MonthlyEntry> queryMonthlyMau(YearMonth from, YearMonth to) {
        String sql = String.format("""
            SELECT date_trunc('month', visit_date) AS month, COUNT(DISTINCT visitor_key) AS mau
            FROM "%s"."%s"
            WHERE visit_date BETWEEN DATE '%s' AND DATE '%s'
            GROUP BY date_trunc('month', visit_date)
            ORDER BY month
            """, database, table, from.atDay(1), to.atEndOfMonth());

        log.info("[Athena] 월별 MAU 쿼리: from={} to={}", from, to);
        List<Row> rows = runQuery(sql);

        List<MonthlyEntry> result = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) { // 첫 행은 헤더
            List<Datum> data = rows.get(i).data();
            String rawDate = data.get(0).varCharValue();
            LocalDate month = parseAthenaDate(rawDate);
            long mau = Long.parseLong(data.get(1).varCharValue());
            result.add(new MonthlyEntry(month, mau));
        }
        return result;
    }

    private List<Row> runQuery(String sql) {
        String outputLocation = "s3://" + outputBucket + "/analytics/athena-results/";
        String executionId = athenaClient.startQueryExecution(
            StartQueryExecutionRequest.builder()
                .queryString(sql)
                .queryExecutionContext(QueryExecutionContext.builder().database(database).build())
                .resultConfiguration(ResultConfiguration.builder().outputLocation(outputLocation).build())
                .build()
        ).queryExecutionId();

        for (int attempt = 0; attempt < POLL_MAX_RETRIES; attempt++) {
            QueryExecutionStatus status = athenaClient.getQueryExecution(
                GetQueryExecutionRequest.builder().queryExecutionId(executionId).build()
            ).queryExecution().status();

            QueryExecutionState state = status.state();
            if (state == QueryExecutionState.SUCCEEDED) {
                return athenaClient.getQueryResults(
                    GetQueryResultsRequest.builder().queryExecutionId(executionId).build()
                ).resultSet().rows();
            }
            if (state == QueryExecutionState.FAILED || state == QueryExecutionState.CANCELLED) {
                throw new IllegalStateException("Athena 쿼리 실패: " + status.stateChangeReason());
            }

            try {
                Thread.sleep(POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Athena 쿼리 대기 중 인터럽트 발생", e);
            }
        }
        throw new IllegalStateException("Athena 쿼리 타임아웃 (30초 초과)");
    }

    // Athena date_trunc 결과: "2026-01-01" 또는 "2026-01-01 00:00:00.000"
    private LocalDate parseAthenaDate(String raw) {
        return LocalDate.parse(raw.length() > 10 ? raw.substring(0, 10) : raw);
    }
}
