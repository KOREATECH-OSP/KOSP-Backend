package io.swkoreatech.kosp.domain.analytics.model;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "analytics_export_jobs")
@Getter
@NoArgsConstructor
public class AnalyticsExportJob {

    @Id
    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "status", nullable = false, length = 10)
    private String status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "exported_at_utc")
    private Instant exportedAtUtc;

    public static AnalyticsExportJob pending(LocalDate visitDate) {
        AnalyticsExportJob job = new AnalyticsExportJob();
        job.visitDate = visitDate;
        job.status = "PENDING";
        job.attemptCount = 0;
        return job;
    }

    public void markSuccess() {
        this.status = "SUCCESS";
        this.exportedAtUtc = Instant.now();
        this.lastError = null;
    }

    public void markFailed(String errorMessage) {
        this.status = "FAILED";
        this.attemptCount++;
        this.lastError = errorMessage;
    }

    public void resetToPending() {
        this.status = "PENDING";
    }
}
