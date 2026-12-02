package io.swkoreatech.kosp.domain.analytics.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.swkoreatech.kosp.domain.analytics.model.AnalyticsExportJob;

public interface AnalyticsExportJobRepository extends JpaRepository<AnalyticsExportJob, LocalDate> {

    List<AnalyticsExportJob> findAllByStatus(String status);
}
