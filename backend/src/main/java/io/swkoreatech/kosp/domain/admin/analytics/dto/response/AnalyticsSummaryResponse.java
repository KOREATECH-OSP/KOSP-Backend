package io.swkoreatech.kosp.domain.admin.analytics.dto.response;

public record AnalyticsSummaryResponse(
    long todayDau,
    long thisMonthMau
) {
}
