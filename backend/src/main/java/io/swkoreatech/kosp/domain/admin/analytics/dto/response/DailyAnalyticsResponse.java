package io.swkoreatech.kosp.domain.admin.analytics.dto.response;

import java.time.LocalDate;
import java.util.List;

public record DailyAnalyticsResponse(
    List<DailyEntry> data
) {
    public record DailyEntry(LocalDate date, long dau) {}
}
