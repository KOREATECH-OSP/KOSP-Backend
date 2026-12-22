package io.swkoreatech.kosp.domain.admin.analytics.dto.response;

import java.time.LocalDate;
import java.util.List;

public record MonthlyAnalyticsResponse(
    List<MonthlyEntry> data
) {
    public record MonthlyEntry(LocalDate month, long mau) {}
}
